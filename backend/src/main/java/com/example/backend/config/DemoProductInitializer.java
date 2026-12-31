package com.example.backend.config;

import com.example.backend.category.entity.Category;
import com.example.backend.category.repository.CategoryRepository;
import com.example.backend.product.entity.Product;
import com.example.backend.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DemoProductInitializer implements ApplicationRunner {
    private static final Logger logger = LoggerFactory.getLogger(DemoProductInitializer.class);
    private static final List<DemoCategory> CATEGORIES = List.of(
            new DemoCategory("Tecnología",
                    "Dispositivos y soluciones tecnológicas para trabajar, crear y disfrutar.",
                    "https://images.unsplash.com/photo-1518770660439-4636190af475?auto=format&fit=crop&w=1000&q=85"),
            new DemoCategory("Hogar",
                    "Objetos funcionales y de diseño para hacer de cada espacio un lugar especial.",
                    "https://images.unsplash.com/photo-1600210492486-724fe5c67fb0?auto=format&fit=crop&w=1000&q=85"),
            new DemoCategory("Moda",
                    "Prendas y calzado versátiles para expresar tu estilo todos los días.",
                    "https://images.unsplash.com/photo-1483985988355-763728e1935b?auto=format&fit=crop&w=1000&q=85"),
            new DemoCategory("Deportes",
                    "Equipamiento y accesorios para moverte, entrenar y disfrutar al aire libre.",
                    "https://images.unsplash.com/photo-1461896836934-ffe607ba8211?auto=format&fit=crop&w=1000&q=85"),
            new DemoCategory("Belleza",
                    "Cuidado personal y productos de belleza para acompañar tus rutinas.",
                    "https://images.unsplash.com/photo-1608248543803-ba4f8c70ae0b?auto=format&fit=crop&w=1000&q=85"),
            new DemoCategory("Accesorios",
                    "Detalles prácticos y elegantes para completar cualquier combinación.",
                    "https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=1000&q=85")
    );

    private static final List<DemoProduct> PRODUCTS = List.of(
            new DemoProduct("Tecnología", "DEMO - Smartphone Aura X5",
                    "Producto ficticio de demostración: smartphone con pantalla nítida, cámara versátil y batería duradera.",
                    "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?auto=format&fit=crop&w=800&q=80",
                    "589999.00", 12),
            new DemoProduct("Tecnología", "DEMO - Notebook Nova 14",
                    "Producto ficticio de demostración: notebook liviana para estudiar, trabajar y realizar tareas diarias.",
                    "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?auto=format&fit=crop&w=800&q=80",
                    "1099999.00", 6),
            new DemoProduct("Tecnología", "DEMO - Auriculares Pulse",
                    "Producto ficticio de demostración: auriculares de diadema para escuchar música con comodidad.",
                    "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=800&q=80",
                    "129999.00", 18),
            new DemoProduct("Tecnología", "DEMO - Cámara Prisma Compacta",
                    "Producto ficticio de demostración: cámara digital compacta para registrar viajes y momentos cotidianos.",
                    "https://images.unsplash.com/photo-1516035069371-29a1b244cc32?auto=format&fit=crop&w=800&q=80",
                    "429999.00", 8),
            new DemoProduct("Hogar", "DEMO - Lámpara Arco Nordic",
                    "Producto ficticio de demostración: lámpara de mesa de líneas simples para sumar luz cálida al hogar.",
                    "https://images.unsplash.com/photo-1507473885765-e6ed057f782c?auto=format&fit=crop&w=800&q=80",
                    "89999.00", 14),
            new DemoProduct("Hogar", "DEMO - Banqueta Nórdica",
                    "Producto ficticio de demostración: banqueta auxiliar de madera y líneas simples para el hogar.",
                    "https://images.unsplash.com/photo-1503602642458-232111445657?auto=format&fit=crop&w=800&q=80",
                    "379999.00", 4),
            new DemoProduct("Hogar", "DEMO - Sofá Modular Bruma",
                    "Producto ficticio de demostración: sofá amplio de estilo moderno para compartir momentos en casa.",
                    "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?auto=format&fit=crop&w=800&q=80",
                    "729999.00", 3),
            new DemoProduct("Hogar", "DEMO - Juego de Cama Serena",
                    "Producto ficticio de demostración: ropa de cama de tonos neutros para renovar el dormitorio.",
                    "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?auto=format&fit=crop&w=800&q=80",
                    "149999.00", 10),
            new DemoProduct("Moda", "DEMO - Campera Urbana",
                    "Producto ficticio de demostración: campera versátil de inspiración urbana para media estación.",
                    "https://images.unsplash.com/photo-1551028719-00167b16eac5?auto=format&fit=crop&w=800&q=80",
                    "189999.00", 7),
            new DemoProduct("Moda", "DEMO - Camisa Lino Natural",
                    "Producto ficticio de demostración: camisa liviana de estilo relajado para combinar a diario.",
                    "https://images.unsplash.com/photo-1603252109303-2751441dd157?auto=format&fit=crop&w=800&q=80",
                    "79999.00", 15),
            new DemoProduct("Moda", "DEMO - Zapatillas Urbanas",
                    "Producto ficticio de demostración: calzado casual con diseño colorido para looks cotidianos.",
                    "https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=800&q=80",
                    "139999.00", 11),
            new DemoProduct("Moda", "DEMO - Bolso Tote Diario",
                    "Producto ficticio de demostración: bolso amplio y práctico para acompañar actividades diarias.",
                    "https://images.unsplash.com/photo-1548036328-c9fa89d128fa?auto=format&fit=crop&w=800&q=80",
                    "109999.00", 9),
            new DemoProduct("Deportes", "DEMO - Pelota Match",
                    "Producto ficticio de demostración: pelota de fútbol para partidos recreativos y entrenamiento.",
                    "https://images.unsplash.com/photo-1579952363873-27f3bade9f55?auto=format&fit=crop&w=800&q=80",
                    "49999.00", 20),
            new DemoProduct("Deportes", "DEMO - Set de Mancuernas Fit",
                    "Producto ficticio de demostración: mancuernas compactas para rutinas de fuerza en casa.",
                    "https://images.unsplash.com/photo-1583454110551-21f2fa2afe61?auto=format&fit=crop&w=800&q=80",
                    "89999.00", 12),
            new DemoProduct("Deportes", "DEMO - Mat Yoga Confort",
                    "Producto ficticio de demostración: colchoneta antideslizante para estiramiento y yoga.",
                    "https://images.unsplash.com/photo-1544367567-0f2fcb009e0b?auto=format&fit=crop&w=800&q=80",
                    "39999.00", 16),
            new DemoProduct("Deportes", "DEMO - Bicicleta Urbana",
                    "Producto ficticio de demostración: bicicleta de paseo para recorridos urbanos y recreativos.",
                    "https://images.unsplash.com/photo-1485965120184-e220f721d03e?auto=format&fit=crop&w=800&q=80",
                    "459999.00", 5),
            new DemoProduct("Belleza", "DEMO - Sérum Vitamina C",
                    "Producto ficticio de demostración: sérum facial para complementar una rutina de cuidado de la piel.",
                    "https://images.unsplash.com/photo-1556228720-195a672e8a03?auto=format&fit=crop&w=800&q=80",
                    "32999.00", 18),
            new DemoProduct("Belleza", "DEMO - Paleta Nude",
                    "Producto ficticio de demostración: paleta de tonos neutros para crear maquillajes versátiles.",
                    "https://images.unsplash.com/photo-1522335789203-aabd1fc54bc9?auto=format&fit=crop&w=800&q=80",
                    "45999.00", 13),
            new DemoProduct("Belleza", "DEMO - Perfume Brisa Floral",
                    "Producto ficticio de demostración: fragancia de inspiración floral para uso diario.",
                    "https://images.unsplash.com/photo-1594035910387-fea47794261f?auto=format&fit=crop&w=800&q=80",
                    "69999.00", 8),
            new DemoProduct("Belleza", "DEMO - Set de Brochas Esenciales",
                    "Producto ficticio de demostración: set de brochas para aplicar y difuminar maquillaje.",
                    "https://images.unsplash.com/photo-1596462502278-27bfdc403348?auto=format&fit=crop&w=800&q=80",
                    "27999.00", 17),
            new DemoProduct("Accesorios", "DEMO - Lentes Sol Polarizados",
                    "Producto ficticio de demostración: lentes de sol de diseño clásico para uso cotidiano.",
                    "https://images.unsplash.com/photo-1511499767150-a48a237f0083?auto=format&fit=crop&w=800&q=80",
                    "54999.00", 14),
            new DemoProduct("Accesorios", "DEMO - Reloj Minimal Acero",
                    "Producto ficticio de demostración: reloj de pulsera de estética minimalista y correa metálica.",
                    "https://images.unsplash.com/photo-1524592094714-0f0654e20314?auto=format&fit=crop&w=800&q=80",
                    "119999.00", 7),
            new DemoProduct("Accesorios", "DEMO - Cartera Crossbody",
                    "Producto ficticio de demostración: cartera compacta con correa para llevar manos libres.",
                    "https://images.unsplash.com/photo-1584917865442-de89df76afd3?auto=format&fit=crop&w=800&q=80",
                    "89999.00", 9),
            new DemoProduct("Accesorios", "DEMO - Set de Pulseras",
                    "Producto ficticio de demostración: set de pulseras decorativas para complementar distintos estilos.",
                    "https://images.unsplash.com/photo-1606760227091-3dd870d97f1d?auto=format&fit=crop&w=800&q=80",
                    "19999.00", 22)
    );

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Map<String, Category> categoriesByName = new HashMap<>();
        int insertedCategories = 0;
        for (DemoCategory seed : CATEGORIES) {
            Optional<Category> existingCategory = categoryRepository.findByNameIgnoreCase(seed.name());
            Category category;
            if (existingCategory.isPresent()) {
                category = existingCategory.get();
            } else {
                category = categoryRepository.save(toEntity(seed));
                insertedCategories++;
            }
            categoriesByName.put(normalize(seed.name()), category);
        }

        int insertedProducts = 0;
        for (DemoProduct seed : PRODUCTS) {
            Category category = categoriesByName.get(normalize(seed.category()));
            if (productRepository.existsByNameIgnoreCase(seed.name())) {
                continue;
            }

            Product product = new Product();
            product.setName(seed.name());
            product.setDescription(seed.description());
            product.setImage(seed.image());
            product.setPrice(new BigDecimal(seed.price()));
            product.setStock(seed.stock());
            product.setCategory(category);
            productRepository.save(product);
            insertedProducts++;
        }

        logger.info("Inicialización del catálogo demo finalizada. Categorías nuevas: {}, productos nuevos: {}",
                insertedCategories, insertedProducts);
    }

    private Category toEntity(DemoCategory seed) {
        Category category = new Category();
        category.setName(seed.name());
        category.setDescription(seed.description());
        category.setImage(seed.image());
        return category;
    }

    private String normalize(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }

    private record DemoCategory(String name, String description, String image) {
    }

    private record DemoProduct(
            String category,
            String name,
            String description,
            String image,
            String price,
            int stock
    ) {
    }
}
