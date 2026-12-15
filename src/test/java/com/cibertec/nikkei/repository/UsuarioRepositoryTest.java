package com.cibertec.nikkei.repository;
import com.cibertec.nikkei.model.Usuario;
import org.springframework.beans.factory.annotation.Autowired;
import java.time.LocalTime;
import java.math.BigDecimal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class UsuarioRepositoryTest extends RepositorioCrudTestBase<Usuario> {
    @Autowired UsuarioRepository repo;
    @Autowired PasswordEncoder encoder;
    @Test void passwordGuardadoComoBCrypt() {
        Usuario usuario = persistir("HASH");
        String hash = repo.findById(usuario.getId()).orElseThrow().getPassword();
        assertThat(hash).startsWith("$2").isNotEqualTo("prueba123");
        assertThat(encoder.matches("prueba123", hash)).isTrue();
        assertThat(encoder.matches("incorrecta", hash)).isFalse();
    }
    @Override UsuarioRepository repositorio() { return repo; }
    @Override Usuario nuevo(String s) { return Usuario.builder().nombreCompleto("Usuario " + s).email("usuario" + s + "@example.test").password(encoder.encode("prueba123")).build(); }
    @Override Long id(Usuario entidad) { return entidad.getId(); }
    @Override String valor(Usuario entidad) { return entidad.getNombreCompleto(); }
    @Override void modificar(Usuario entidad) { entidad.setNombreCompleto("Usuario editado"); }
    @Override String valorModificado() { return "Usuario editado"; }
}
