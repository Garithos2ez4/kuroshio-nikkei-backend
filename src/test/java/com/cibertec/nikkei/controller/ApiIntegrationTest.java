package com.cibertec.nikkei.controller;

import com.cibertec.nikkei.model.*;
import com.cibertec.nikkei.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import java.net.URI;
import java.net.http.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;
import java.util.regex.Pattern;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:h2:mem:nikkei-http;MODE=MySQL;DB_CLOSE_DELAY=-1")
@ActiveProfiles("test")
class ApiIntegrationTest {
    @LocalServerPort int port;
    @Autowired UsuarioRepository usuarios;
    @Autowired MesaRepository mesas;
    @Autowired PlatoRepository platos;
    @Autowired HorarioRepository horarios;
    @Autowired ReservaRepository reservas;
    @Autowired PasswordEncoder encoder;
    private final HttpClient http = HttpClient.newHttpClient();
    private String email;
    private String anfitrion;
    private String sufijo;

    @BeforeEach void preparar() {
        sufijo = UUID.randomUUID().toString().substring(0,8);
        email = crearUsuario("admin", "ADMIN", true);
        anfitrion = crearUsuario("host", "ANFITRION", true);
    }
    private String crearUsuario(String prefijo, String rol, boolean activo) {
        String correo = prefijo + sufijo + "@example.test";
        usuarios.saveAndFlush(Usuario.builder().nombreCompleto("Usuario prueba").email(correo)
                .password(encoder.encode("prueba123")).rol(rol).activo(activo).build());
        return correo;
    }
    private HttpResponse<String> enviar(String metodo, String ruta, String json, String token) throws Exception {
        var req = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api" + ruta))
                .header("Content-Type", "application/json").timeout(java.time.Duration.ofSeconds(15));
        if (token != null) req.header("Authorization", "Bearer " + token);
        return http.send(req.method(metodo, json == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(json)).build(), HttpResponse.BodyHandlers.ofString());
    }
    private HttpResponse<String> login(String correo, String password) throws Exception {
        return enviar("POST", "/auth/login", """
                {"email":"%s","password":"%s"}
                """.formatted(correo,password), null);
    }
    private String token(String correo) throws Exception {
        var respuesta = login(correo, "prueba123");
        assertThat(respuesta.statusCode()).as(respuesta.body()).isEqualTo(200);
        var m = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"").matcher(respuesta.body());
        assertThat(m.find()).isTrue(); return m.group(1);
    }
    private long id(HttpResponse<String> respuesta) {
        var m = Pattern.compile("\"id\"\\s*:\\s*(\\d+)").matcher(respuesta.body());
        assertThat(m.find()).as(respuesta.body()).isTrue(); return Long.parseLong(m.group(1));
    }
    private void estado(HttpResponse<String> r, int codigo) { assertThat(r.statusCode()).as(r.body()).isEqualTo(codigo); }

    @Test void loginCorrectoYPerfil() throws Exception {
        String jwt = token(email);
        var perfil = enviar("GET", "/auth/me", null, jwt);
        estado(perfil,200); assertThat(perfil.body()).contains(email).doesNotContain("prueba123");
    }
    @Test void loginInvalido() throws Exception { estado(login(email,"incorrecta"),401); }
    @Test void loginValidaCampos() throws Exception { estado(login("no-email",""),400); }
    @Test void loginUsuarioInactivo() throws Exception { estado(login(crearUsuario("inactivo","ANFITRION",false),"prueba123"),401); }
    @Test void apiProtegida() throws Exception {
        estado(enviar("GET","/mesas",null,null),401);
        estado(enviar("GET","/mesas",null,"invalido"),401);
    }
    @Test void registroSoloAdmin() throws Exception {
        String nuevo = "nuevo" + sufijo + "@example.test";
        String datos = """
                {"nombreCompleto":"Nuevo usuario","email":"%s","password":"clave123","rol":"ADMIN"}
                """.formatted(nuevo);
        estado(enviar("POST","/auth/register",datos,null),401);
        estado(enviar("POST","/auth/register",datos,token(anfitrion)),403);
        estado(enviar("POST","/auth/register",datos,token(email)),201);
        assertThat(usuarios.findByEmail(nuevo).orElseThrow().getRol()).isEqualTo("ADMIN");
        assertThat(encoder.matches("clave123", usuarios.findByEmail(nuevo).orElseThrow().getPassword())).isTrue();
        estado(login(nuevo,"clave123"),200);
    }
    @Test void crudMesasPersiste() throws Exception {
        String jwt = token(email);
        String datos = """
                {"codigo":"M-%s","ambiente":"Salón","capacidad":4,"ubicacion":"Prueba","disponible":true}
                """.formatted(sufijo);
        var creada = enviar("POST","/mesas",datos,jwt); estado(creada,201); long id = id(creada);
        assertThat(mesas.findById(id)).isPresent();
        estado(enviar("GET","/mesas",null,jwt),200); estado(enviar("GET","/mesas/"+id,null,jwt),200);
        estado(enviar("PUT","/mesas/"+id,datos.replace("Salón","Terraza"),jwt),200);
        assertThat(mesas.findById(id).orElseThrow().getAmbiente()).isEqualTo("Terraza");
        estado(enviar("DELETE","/mesas/"+id,null,jwt),204); assertThat(mesas.findById(id)).isEmpty();
        estado(enviar("GET","/mesas/"+id,null,jwt),404);
    }
    @Test void crudPlatosPersiste() throws Exception {
        String jwt = token(email);
        String datos = """
                {"codigo":"P-%s","nombre":"Roll %s","descripcion":"Prueba","piezas":10,"precio":25.90,"categoria":"Rolls","disponible":true}
                """.formatted(sufijo,sufijo);
        var creado = enviar("POST","/platos",datos,jwt); estado(creado,201); long id = id(creado);
        assertThat(platos.findById(id)).isPresent();
        estado(enviar("GET","/platos",null,jwt),200); estado(enviar("GET","/platos/"+id,null,jwt),200);
        estado(enviar("PUT","/platos/"+id,datos.replace("25.90","30.00"),jwt),200);
        assertThat(platos.findById(id).orElseThrow().getPrecio()).isEqualByComparingTo("30.00");
        estado(enviar("DELETE","/platos/"+id,null,jwt),204); assertThat(platos.findById(id)).isEmpty();
    }
    @Test void crudReservasYHorariosPersiste() throws Exception {
        String jwt = token(email);
        Mesa mesa = mesas.saveAndFlush(Mesa.builder().codigo("R-"+sufijo).ambiente("Salón").capacidad(4).ubicacion("Prueba").build());
        Horario horario = horarios.saveAndFlush(Horario.builder().codigo("H-"+sufijo).turno("Prueba")
                .horaInicio(LocalTime.NOON).horaFin(LocalTime.of(14,0)).build());
        estado(enviar("GET","/horarios",null,jwt),200);
        estado(enviar("GET","/horarios/"+horario.getId(),null,jwt),200);
        String datos = """
                {"clienteNombre":"Cliente Demo","clienteTelefono":"900000001","clienteEmail":"c%s@example.test","fechaReserva":"%s","horarioId":%d,"numeroPersonas":2,"experienciaNikkei":"Carta Nikkei","estado":"PENDIENTE","mesaId":%d}
                """.formatted(sufijo,LocalDate.now().plusDays(1),horario.getId(),mesa.getId());
        var creada = enviar("POST","/reservas",datos,jwt); estado(creada,201); long id = id(creada);
        assertThat(reservas.findById(id)).isPresent();
        estado(enviar("GET","/reservas",null,jwt),200); estado(enviar("GET","/reservas/"+id,null,jwt),200);
        estado(enviar("POST","/reservas",datos,jwt),409);
        estado(enviar("PUT","/reservas/"+id,datos.replace("PENDIENTE","CANCELADA"),jwt),200);
        assertThat(reservas.findById(id).orElseThrow().getBloqueActivo()).isNull();
        var nueva = enviar("POST","/reservas",datos,jwt); estado(nueva,201); long otra = id(nueva);
        estado(enviar("DELETE","/reservas/"+id,null,jwt),204); assertThat(reservas.findById(id)).isEmpty();
        estado(enviar("DELETE","/reservas/"+otra,null,jwt),204);
    }
}
