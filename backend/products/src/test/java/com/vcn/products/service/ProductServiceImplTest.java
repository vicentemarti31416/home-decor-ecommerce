package com.vcn.products.service;

import com.vcn.products.client.UserClient;
import com.vcn.products.exception.NotFoundException;
import com.vcn.products.exception.UpdatingStockException;
import com.vcn.products.model.*;
import com.vcn.products.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.parameters.P;
import org.springframework.security.oauth2.jwt.Jwt;

import java.math.BigDecimal;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;
    @Mock
    private ImageUploadService imageUploadService;
    @Mock
    private UserClient userClient;
    @Mock
    private RatingService ratingService;

    @InjectMocks
    private ProductServiceImpl productService;

    @Test
    void findAllProductResponseById_withValidData_returnsProductResponseList() {
        List<Long> ids = List.of(1L, 3L);
        List<Product> products = List.of(getProduct(1L), getProduct(3L));
        when(productRepository.findByIdIn(ids)).thenReturn(Optional.of(products));
        List<ProductResponse> productList = productService.findAllProductResponseById(ids);
        assertThat(productList).hasSize(2);
        assertThat(productList.getFirst().price()).isEqualTo(19.99);
        assertThat(productList.getFirst().photo()).isEqualTo("https://img/1.jpg");
    }

    @Test
    void findAllProductResponseById_withInvalidData_returns404() {
        assertThatThrownBy(() -> productService
                .findAllProductResponseById(null))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Listado de productos no encontrado");
    }

    @Test
    void deleteImageByPublicId_withValidData_returnsResult() {
        when(imageUploadService.deleteImageByPublicId("1")).thenReturn("deleted");
        String result = productService.deleteImageByPublicId("1");
        assertThat(result).isEqualTo("deleted");
    }

    @Test
    void deleteImageByPublicId_whenImageServiceFails_returnsRuntime() {
        when(imageUploadService.deleteImageByPublicId("1")).thenThrow(new RuntimeException("Could not delete image"));
        assertThatThrownBy(() -> productService.deleteImageByPublicId("1"))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Could not delete image");
    }

    @Test
    void addRating_withValidData_savesProduct() {
        Product productDB = getProduct(1L);
        when(productRepository.findById(1L)).thenReturn(Optional.of(productDB));
        ArgumentCaptor<Product> productCaptor = ArgumentCaptor.forClass(Product.class);
        RatingRequest ratingRequest = getRatingRequest(3, 1L);
        productService.addRating(ratingRequest, getToken("vicente@gmail.com"));
        verify(productRepository).save(productCaptor.capture());
        Product productCaptured = productCaptor.getValue();
        assertThat(productCaptured.getRating()).isEqualTo(3);
    }

    @Test
    void addRating_withInvalidData_throwsNotFound() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> productService
                .findById(1L))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Producto no encontrado");
    }

    @Test
    void updateRating_withValidData_returnsProductUpdated() {
        Product product = getProduct(1L);
        Rating rating = getRating(1L, 3, "vicente@gmail.com", product);
        rating.setComment("antiguo");
        when(ratingService.findById(1L)).thenReturn(rating);
        when(productRepository.save(product)).thenReturn(product);
        RatingRequest ratingRequest = getRatingRequest(5, 1L);
        productService.updateRating(ratingRequest, 1L, getToken("vicente@gmail.com"));
        assertThat(rating.getComment()).isEqualTo("comentario");
        assertThat(rating.getStars()).isEqualTo(5);
        verify(productRepository).save(product);
    }

    @Test
    void updateRating_withInvalidRating_throwsNotFound() {
        when(ratingService.findById(1L)).thenThrow(new NotFoundException("Reseña no encontrada"));
        assertThatThrownBy(() -> productService
                .updateRating(null, 1L, getToken("vicente@gmail.com")))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Reseña no encontrada");
        verifyNoInteractions(productRepository);
    }

    @Test
    void setRatingAverage_withValidData_setsRating() {
        Product product = getProduct(1L);
        Rating rating = getRating(1L, 5, "vicente@gmail.com", product);
        product.getRatings().add(rating);
        productService.setRatingAverage(product);
        assertThat(product.getRating()).isEqualTo(5);
    }

    @Test
    void setTotalStars_withValidData_setsStars() {
        Product product = getProduct(1L);
        Rating rating = getRating(1L, 3, "vicente@gmail.com", product);
        product.getRatings().add(rating);
        productService.setTotalStars(product);
        assertThat(product.getStatistics().getFirst()).isOne();
    }

    @Test
    void setStarsIndexed_withValidData_setStatistics() {
        Product product = getProduct(1L);
        RatingRequest ratingRequest = getRatingRequest(5, 1L);
        productService.setStarsIndexed(product, ratingRequest);
        assertThat(product.getStatistics().get(5)).isOne();
    }

    @Test
    void updateStarsIndexed_withValidData_updatesStatistics() {
        Product product = getProduct(1L);
        Rating rating = getRating(1L, 3, "vicente@gmail.com", product);
        product.getRatings().add(rating);
        product.getStatistics().set(0, 1);
        product.getStatistics().set(3, 1);
        RatingRequest ratingRequest = getRatingRequest(5, 1L);
        productService.updateStarsIndexed(product, rating, ratingRequest);
        assertThat(product.getStatistics()).containsExactly(1, 0, 0, 0, 0, 1);
    }

    @Test
    void findByIdRestClient_withValidData_returnsProductRecord() {
        Product product = getProduct(1L);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        ProductRecord productRecord = productService.findByIdRestClient(1L);
        assertThat(productRecord.id()).isOne();
    }

    @Test
    void findByIdRestClient_withNonExistingProduct_throwsNotFound() {
        when(productRepository
                .findById(1L))
                .thenReturn(Optional.empty());
        assertThatThrownBy(() -> productService
                .findByIdRestClient(1L))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Producto no encontrado");
    }

    @Test
    void updateStock_withValidData_returnsOK() {
        Product product = getProduct(1L);
        product.setStock(1L);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        productService.updateStock(Map.of(1L, 1L));
        assertThat(product.getStock()).isZero();
        verify(productRepository).save(product);
    }

    @Test
    void updateStock_withNonExistingProduct_returnsUpdatingStockException() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> productService
                .updateStock(Map.of(1L, 1L)))
                .isInstanceOf(UpdatingStockException.class)
                .hasMessage("Problema actualizando el stock");
    }

    @Test
    void saveWithPhoto_withValidData_returnsProductSaved() {
        Product product = getProduct(1L);
        Photo photo = getPhoto("1", "https://img/1.jpg");
        product.setPhotos(List.of(photo));
        when(productRepository.save(product)).thenReturn(product);
        productService.saveWithPhoto(product);
        assertThat(product.getPhotos()).hasSize(1);
        assertThat(product.getPhotos().getFirst().getPublicId()).isEqualTo("1");
        assertThat(product.getPhotos().getFirst().getUrl()).isEqualTo("https://img/1.jpg");
        verify(productRepository).save(product);
    }

    @Test
    void updateProduct_withValidData_returnsProductUpdated() {
        Product product = getProduct(1L);
        product.setName("jarrón oriental");
        product.setDescription("oriental");
        product.setPrice(BigDecimal.valueOf(10));
        product.setCategory("orientales");
        product.setReference("#1");
        Product productNew = getProduct(1L);
        productNew.setName("jarrón moderno");
        productNew.setDescription("moderno");
        productNew.setPrice(BigDecimal.valueOf(20));
        productNew.setCategory("modernos");
        productNew.setReference("#1");
        Photo photoNew = getPhoto("1", "https://img/moderno.jpg");
        List<Photo> photos = new ArrayList<>();
        photos.add(photoNew);
        product.setPhotos(photos);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        productService.updateProduct(productNew);
        assertThat(product.getName()).isEqualTo("jarrón moderno");
        verify(productRepository).save(product);
    }

    private Product getProduct(Long id) {
        Product product = new Product();
        product.setId(id);
        product.setName("producto " + id);
        product.setDescription("descripción");
        product.setPrice(new BigDecimal("19.99"));
        product.setReference("#" + id);
        product.setStock(10L);
        product.setRating(4.0);
        product.setStatistics(new ArrayList<>(Collections.nCopies(6, 0)));
        product.setPhotos(new ArrayList<>(List.of(getPhoto(id.toString(), "https://img/" + id + ".jpg"))));
        product.setRatings(new ArrayList<>());
        return product;
    }

    private Photo getPhoto(String publicId, String url) {
        Photo photo = new Photo();
        photo.setPublicId(publicId);
        photo.setUrl(url);
        return photo;
    }

    private RatingRequest getRatingRequest(int stars, Long productId) {
        return new RatingRequest(stars, "comentario", productId);
    }

    private Rating getRating(Long id, int stars, String username, Product product) {
        return new Rating(id, stars, "comentario", "nombre", username, product);
    }

    private Jwt getToken(String subject) {
        return Jwt.withTokenValue("token").header("alg", "none").subject(subject).build();
    }
}
