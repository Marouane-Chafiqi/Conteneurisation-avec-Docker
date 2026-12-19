package ma.ens.springdocker;

import org.springframework.web.bind.annotation.*;

import java.net.InetAddress;
import java.util.List;
import java.util.Map;

@RestController
public class ProductController {

    private final ProductRepository repository;

    public ProductController(ProductRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/")
    public Map<String, Object> home() throws Exception {
        return Map.of(
                "application", "springdocker",
                "message", "Spring Boot tourne dans un conteneur Docker",
                "container", InetAddress.getLocalHost().getHostName(),
                "products", repository.count(),
                "endpoints", List.of("GET /api/products", "POST /api/products"));
    }

    @GetMapping("/api/products")
    public List<Product> all() {
        return repository.findAll();
    }

    @PostMapping("/api/products")
    public Product create(@RequestBody Product product) {
        product.setId(null);
        return repository.save(product);
    }
}
