package biblioteca;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@SpringBootApplication
public class BibliotecaApp {
    public static void main(String[] args) {
        SpringApplication.run(BibliotecaApp.class, args);
    }

    @Bean
    SecurityFilterChain seguridad(HttpSecurity http) throws Exception {
        return http.csrf(c -> c.disable())
                .authorizeHttpRequests(a -> a
                        .requestMatchers(HttpMethod.GET, "/**").permitAll()
                        .requestMatchers("/error").permitAll()
                        .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults())
                .build();
    }

    @Bean
    InMemoryUserDetailsManager usuario(@Value("${app.user}") String user, @Value("${app.password}") String pass) {
        return new InMemoryUserDetailsManager(User.withUsername(user).password("{noop}" + pass).build());
    }

    // Datos iniciales, solo si la base esta vacia
    @Bean
    CommandLineRunner datos(AutorRepo autores, LibroRepo libros) {
        return args -> {
            if (autores.count() > 0) return;
            Autor rulfo = autores.save(new Autor("Juan Rulfo"));
            Autor gabo = autores.save(new Autor("Gabriel Garcia Marquez"));
            libros.save(new Libro("Pedro Paramo", "General", rulfo));
            libros.save(new Libro("Cien anos de soledad", "General", gabo));
            Autor dahl = autores.save(new Autor("Roald Dahl"));
            libros.save(new Libro("Matilda", "Infantil", dahl));
        };
    }
}
