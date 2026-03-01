package com.business.services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.business.entities.Product;
import com.business.repositories.ProductRepository;

// @Service annotation batata hai ki yeh class Spring Service hai
// Product-related saari business logic yahan handle hoti hai
@Service
public class ProductServices 
{
    // @Autowired se Spring automatically ProductRepository inject karega
    @Autowired
    private ProductRepository productRepository;
    
    // Image store karne ki directory path
    // Static folder ke andar uploads/products/ folder mein images save hongi
    private final String IMAGE_DIRECTORY = "src/main/resources/static/uploads/products/";

    // ========== ADD PRODUCT WITH IMAGE ==========
    // Yeh method naya product add karta hai with image upload
    public Product addProduct(Product p, MultipartFile file) throws IOException
    {
        // Set default values if not set
        // Agar category nahi di to default "Green Tea" set karo
        if (p.getCategory() == null || p.getCategory().isEmpty()) {
            p.setCategory("Green Tea");
        }
        p.setInStock(true);   // Default - stock mein hai
        p.setOrganic(true);    // Default - organic hai
        
        // Pehle product ko database mein save karo (ID generate hone ke liye)
        Product savedProduct = this.productRepository.save(p);
        
        // Agar file di gayi hai (image upload), to image save karo
        if (file != null && !file.isEmpty()) {
            // Directory create karo agar exist nahi karti
            Path uploadPath = Paths.get(IMAGE_DIRECTORY);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            
            // Unique file name generate karo: product_1_123456789.jpg
            String fileName = "product_" + savedProduct.getPid() + "_" + 
                             System.currentTimeMillis() + ".jpg";
            Path filePath = uploadPath.resolve(fileName);
            
            // File copy karo from MultipartFile to destination path
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            
            // Image path set karo (relative path for web access)
            String imagePath = "/uploads/products/" + fileName;
            savedProduct.setImagePath(imagePath);
            
            // Product ko update karo with image path
            savedProduct = this.productRepository.save(savedProduct);
        }
        
        return savedProduct;
    }

    // ========== ADD PRODUCT WITHOUT IMAGE ==========
    // Backward compatibility ke liye - purane code mein yahi use ho raha hoga
    public void addProduct(Product p)
    {
        // Default values set karo
        if (p.getCategory() == null || p.getCategory().isEmpty()) {
            p.setCategory("Green Tea");
        }
        p.setInStock(true);
        p.setOrganic(true);
        
        // Sirf product save karo, image nahi
        this.productRepository.save(p);
    }

    // ========== GET ALL PRODUCTS ==========
    // Saare products ki list return karta hai
    public List<Product> getAllProducts()
    {
        // findAll() - database se saare records fetch karo
        return (List<Product>) this.productRepository.findAll();
    }

    // ========== GET PRODUCT BY ID ==========
    // ID ke basis par product fetch karta hai
    public Product getProduct(int id)
    {
        // findById() optional return karta hai
        Optional<Product> optional = this.productRepository.findById(id);
        // Agar product mila to return karo, nahi to null
        return optional.orElse(null);
    }

    // ========== UPDATE PRODUCT WITH IMAGE ==========
    // Existing product ko update karta hai with image
    public Product updateProduct(Product p, int id, MultipartFile file) throws IOException
    {
        // Pehle check karo product exist karta hai ya nahi
        Optional<Product> optional = this.productRepository.findById(id);
        
        if (optional.isPresent()) {
            Product existing = optional.get(); // Existing product
            p.setPid(id); // ID set karo taaki update ho
            
            // Preserve category if not set in incoming product
            if (p.getCategory() == null || p.getCategory().isEmpty()) {
                p.setCategory(existing.getCategory());
            }
            
            // Agar naya image upload ho raha hai
            if (file != null && !file.isEmpty()) {
                // Old image delete karo
                if (existing.getImagePath() != null) {
                    String oldImagePath = "src/main/resources/static" + existing.getImagePath();
                    Path oldPath = Paths.get(oldImagePath);
                    if (Files.exists(oldPath)) {
                        Files.delete(oldPath);
                    }
                }
                
                // New image save karo
                String fileName = "product_" + id + "_" + System.currentTimeMillis() + ".jpg";
                Path uploadPath = Paths.get(IMAGE_DIRECTORY);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }
                
                Path filePath = uploadPath.resolve(fileName);
                Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
                p.setImagePath("/uploads/products/" + fileName);
            } else {
                // Agar naya image nahi diya to purana image path rakho
                p.setImagePath(existing.getImagePath());
            }
            
            // Updated product save karo
            return this.productRepository.save(p);
        }
        return null; // Product nahi mila
    }

    // ========== UPDATE PRODUCT WITHOUT IMAGE ==========
    // Sirf product details update karo, image nahi
    public void updateProduct(Product p, int id)
    {
        p.setPid(id); // ID set karo
        Optional<Product> optional = this.productRepository.findById(id);
        
        if (optional.isPresent()) {
            Product existing = optional.get();
            
            // Agar image path null hai to purana rakho
            if (p.getImagePath() == null) {
                p.setImagePath(existing.getImagePath());
            }
            // Agar category null hai to purani rakho
            if (p.getCategory() == null || p.getCategory().isEmpty()) {
                p.setCategory(existing.getCategory());
            }
            
            this.productRepository.save(p);
        }
    }

    // ========== DELETE PRODUCT WITH IMAGE ==========
    // Product delete karo aur uska image bhi delete karo
    public void deleteProduct(int id)
    {
        Optional<Product> optional = this.productRepository.findById(id);
        
        if (optional.isPresent()) {
            Product product = optional.get();
            
            // Associated image bhi delete karo
            if (product.getImagePath() != null) {
                try {
                    String imagePath = "src/main/resources/static" + product.getImagePath();
                    Path path = Paths.get(imagePath);
                    if (Files.exists(path)) {
                        Files.delete(path); // Physical file delete
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            
            // Database se record delete
            this.productRepository.deleteById(id);
        }
    }

    // ========== GET PRODUCT BY NAME ==========
    // Name ke basis par product fetch karo
    public Product getProductByName(String name)
    {
        return this.productRepository.findByPname(name);
    }
    
    // ========== GET LATEST PRODUCTS ==========
    // Recently added products fetch karo (top 5 by ID)
    public List<Product> getLatestProducts()
    {
        try {
            return this.productRepository.findTop5ByOrderByPidDesc();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>(); // Error aaye to empty list
        }
    }
    
    // ========== GET ALL PRODUCTS SORTED ==========
    // Saare products sorted by ID (newest first)
    public List<Product> getAllProductsSorted()
    {
        return this.productRepository.findAllByOrderByPidDesc();
    }
    
    // ===== 🔥 CATEGORY METHODS =====
    // Category ke hisaab se products filter karo
    public List<Product> getProductsByCategory(String category) {
        try {
            return this.productRepository.findByCategory(category);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    // Category + inStock filter
    public List<Product> getProductsByCategoryInStock(String category) {
        try {
            return this.productRepository.findByCategoryAndInStockTrue(category);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    // ===== 🔥 PRICE METHODS =====
    // Price range ke hisaab se products
    public List<Product> getProductsByPriceRange(double min, double max) {
        try {
            return this.productRepository.findByPpriceBetween(min, max);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    // Price range + inStock filter
    public List<Product> getProductsByPriceRangeInStock(double min, double max) {
        try {
            return this.productRepository.findByPpriceBetweenAndInStockTrue(min, max);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    // ===== 🔥 SEARCH METHODS =====
    // Product name mein keyword search karo
    public List<Product> searchProductsByName(String keyword) {
        try {
            return this.productRepository.searchProducts(keyword);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    // ===== 🔥 STOCK & ORGANIC METHODS =====
    // In stock products
    public List<Product> getInStockProducts() {
        try {
            return this.productRepository.findByInStockTrue();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    // Organic products
    public List<Product> getOrganicProducts() {
        try {
            return this.productRepository.findByOrganicTrue();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    // In stock + organic
    public List<Product> getInStockOrganicProducts() {
        try {
            return this.productRepository.findByInStockTrueAndOrganicTrue();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    // Category + organic
    public List<Product> getProductsByCategoryAndOrganic(String category) {
        try {
            return this.productRepository.findByCategoryAndOrganicTrue(category);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    // ===== 🔥 COUNT METHODS =====
    // Category wise product count
    public long getProductCountByCategory(String category) {
        try {
            return this.productRepository.countByCategory(category);
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }
    
    // In stock products count
    public long getInStockCount() {
        try {
            return this.productRepository.countByInStockTrue();
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }
    
    // Organic products count
    public long getOrganicCount() {
        try {
            return this.productRepository.countByOrganicTrue();
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }
    
    // ===== 🔥 RELATED PRODUCTS =====
    // Current product se related products suggest karo
    public List<Product> getRelatedProducts(Product product, int limit) {
        try {
            // Pehle same category ke products lo
            List<Product> related = new ArrayList<>();
            
            if (product.getCategory() != null) {
                related = this.productRepository.findByCategoryAndInStockTrue(product.getCategory());
                // Current product ko list se hatao
                related.removeIf(p -> p.getPid() == product.getPid());
            }
            
            // Agar enough products nahi mile, to price range se lo
            if (related.size() < limit) {
                double minPrice = product.getPprice() * 0.7;  // 30% less
                double maxPrice = product.getPprice() * 1.3;  // 30% more
                
                List<Product> priceRelated = this.productRepository.findByPpriceBetween(minPrice, maxPrice);
                priceRelated.removeIf(p -> p.getPid() == product.getPid());
                priceRelated.removeAll(related); // Duplicates hatao
                related.addAll(priceRelated);
            }
            
            // Limit apply karo
            return related.stream().limit(limit).collect(Collectors.toList());
            
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    // ===== 🔥 FEATURED PRODUCTS =====
    // Home page ke liye featured products
    public List<Product> getFeaturedProducts() {
        try {
            // Get 6 in-stock organic products
            return this.productRepository.findByInStockTrueAndOrganicTrue()
                    .stream()
                    .limit(6)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    // ===== 🔥 UPDATE STOCK STATUS =====
    // Product ka stock status update karo
    public void updateStockStatus(int productId, boolean inStock) {
        try {
            Product product = getProduct(productId);
            if (product != null) {
                product.setInStock(inStock);
                this.productRepository.save(product);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // ===== 🔥 BULK OPERATIONS =====
    // Multiple categories ke products ek saath lo
    public List<Product> getProductsByMultipleCategories(List<String> categories) {
        try {
            List<Product> results = new ArrayList<>();
            for (String category : categories) {
                results.addAll(this.productRepository.findByCategoryAndInStockTrue(category));
            }
            return results.stream().distinct().collect(Collectors.toList()); // Duplicates hatao
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
}