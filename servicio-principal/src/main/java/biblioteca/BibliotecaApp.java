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

//aqui esta el basic auth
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
            Autor suzan = autores.save(new Autor("Suzan Colins"));
            Autor ran = autores.save(new Autor("Ransom Riggs"));
            libros.save(new Libro("Los juegos del hambre", "eutopia", suzan));
            libros.save(new Libro("Miss peregrine", "fantasia", ran));
            Autor terry = autores.save(new Autor("Terry Praychett"));
            libros.save(new Libro("Buenos Presagios", "gays", terry));
        };
    }
}

//arranca la app, configura basic auth y crea datos inicialessi esta vacia la base
