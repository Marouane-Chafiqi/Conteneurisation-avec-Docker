package ma.ens.springdocker;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {

    // Ne cree les donnees que si la table est vide : au 2e demarrage, les donnees
    // persistees dans le volume MySQL sont conservees (pas de doublons).
    @Bean
    CommandLineRunner seed(ProductRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(new Product(null, "Clavier", 25.0));
                repository.save(new Product(null, "Souris", 12.5));
            }
        };
    }
}
