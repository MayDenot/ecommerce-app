package com.example.backend.config;

import com.example.backend.category.entity.Category;
import com.example.backend.category.repository.CategoryRepository;
import com.example.backend.product.entity.Product;
import com.example.backend.product.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.DefaultApplicationArguments;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DemoProductInitializerTest {
    private static final Set<String> CATEGORY_NAMES = Set.of(
            "Tecnología", "Hogar", "Moda", "Deportes", "Belleza", "Accesorios"
    );

    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private ProductRepository productRepository;
    @InjectMocks
    private DemoProductInitializer initializer;

    @Test
    void createsSixCategoriesAndTwentyFourProductsOnlyOnce() throws Exception {
        Map<String, Category> categoriesByName = new HashMap<>();
        Set<String> productNames = new HashSet<>();
        AtomicLong categoryIds = new AtomicLong(1);
        when(categoryRepository.findByNameIgnoreCase(anyString()))
                .thenAnswer(invocation -> Optional.ofNullable(
                        categoriesByName.get(normalize(invocation.getArgument(0)))
                ));
        doAnswer(invocation -> {
            Category category = invocation.getArgument(0);
            category.setId(categoryIds.getAndIncrement());
            categoriesByName.put(normalize(category.getName()), category);
            return category;
        }).when(categoryRepository).save(any(Category.class));
        when(productRepository.existsByNameIgnoreCase(anyString()))
                .thenAnswer(invocation -> productNames.contains(invocation.getArgument(0)));
        doAnswer(invocation -> {
            Product product = invocation.getArgument(0);
            productNames.add(product.getName());
            return product;
        }).when(productRepository).save(any(Product.class));

        runInitializerTwice();

        ArgumentCaptor<Category> categories = ArgumentCaptor.forClass(Category.class);
        verify(categoryRepository, times(6)).save(categories.capture());
        Set<String> savedCategoryNames = categories.getAllValues().stream()
                .map(Category::getName)
                .collect(java.util.stream.Collectors.toSet());
        assertEquals(CATEGORY_NAMES, savedCategoryNames);
        assertTrue(categories.getAllValues().stream()
                .allMatch(category -> hasText(category.getDescription()) && hasText(category.getImage())));
        assertEquals(6, categories.getAllValues().stream()
                .map(Category::getImage)
                .distinct()
                .count());

        ArgumentCaptor<Product> products = ArgumentCaptor.forClass(Product.class);
        verify(productRepository, times(24)).save(products.capture());
        assertEquals(24, products.getAllValues().size());
        assertEquals(24, products.getAllValues().stream().map(Product::getName).distinct().count());
        for (Product product : products.getAllValues()) {
            assertNotNull(product.getCategory());
            assertNotNull(product.getCategory().getId());
            assertTrue(CATEGORY_NAMES.contains(product.getCategory().getName()));
            assertTrue(product.getName().startsWith("DEMO -"));
            assertTrue(product.getImage().startsWith("https://images.unsplash.com/photo-"));
            assertTrue(hasText(product.getDescription()));
            assertTrue(product.getPrice().compareTo(BigDecimal.ZERO) > 0);
            assertTrue(product.getStock() > 0);
        }
        assertEquals(24, products.getAllValues().stream()
                .map(Product::getImage)
                .distinct()
                .count());
        assertEquals(30, Stream.concat(
                categories.getAllValues().stream().map(Category::getImage),
                products.getAllValues().stream().map(Product::getImage)
        ).distinct().count());
    }

    @Test
    void preservesExistingCategoriesAndProducts() throws Exception {
        Category existingTechnology = new Category();
        existingTechnology.setId(41L);
        existingTechnology.setName("Tecnología");
        existingTechnology.setDescription("Descripción administrada");
        existingTechnology.setImage("https://example.com/managed-category.jpg");

        Map<String, Category> categoriesByName = new HashMap<>();
        categoriesByName.put(normalize(existingTechnology.getName()), existingTechnology);
        AtomicLong categoryIds = new AtomicLong(42);
        Set<String> existingProducts = Set.of("DEMO - Smartphone Aura X5");
        when(categoryRepository.findByNameIgnoreCase(anyString()))
                .thenAnswer(invocation -> Optional.ofNullable(
                        categoriesByName.get(normalize(invocation.getArgument(0)))
                ));
        doAnswer(invocation -> {
            Category category = invocation.getArgument(0);
            category.setId(categoryIds.getAndIncrement());
            categoriesByName.put(normalize(category.getName()), category);
            return category;
        }).when(categoryRepository).save(any(Category.class));
        when(productRepository.existsByNameIgnoreCase(anyString()))
                .thenAnswer(invocation -> existingProducts.contains(invocation.getArgument(0)));

        initializer.run(new DefaultApplicationArguments(new String[0]));

        verify(categoryRepository, times(5)).save(any(Category.class));
        ArgumentCaptor<Product> products = ArgumentCaptor.forClass(Product.class);
        verify(productRepository, times(23)).save(products.capture());
        assertFalse(products.getAllValues().stream()
                .anyMatch(product -> product.getName().equals("DEMO - Smartphone Aura X5")));
        assertEquals("Descripción administrada", existingTechnology.getDescription());
        assertEquals("https://example.com/managed-category.jpg", existingTechnology.getImage());
    }

    private void runInitializerTwice() throws Exception {
        initializer.run(new DefaultApplicationArguments(new String[0]));
        initializer.run(new DefaultApplicationArguments(new String[0]));
    }

    private static String normalize(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
