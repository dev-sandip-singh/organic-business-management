package com.business.entities;

// ✅ Jakarta import for Spring Boot 3.x
// * import means saare jakarta.persistence annotations ek saath import ho jayenge
import jakarta.persistence.*;  
import java.util.Date;

// @Entity annotation batata hai ki yeh class JPA entity hai
// Iska matlab yeh class database table se map hogi
@Entity
// @Table(name = "payment_transactions") means database mein table ka naam "payment_transactions" hoga
@Table(name = "payment_transactions")
public class PaymentTransaction {

    // ========== PRIMARY KEY ==========
    // @Id annotation batata hai ki yeh field primary key hai
    @Id
    // @GeneratedValue automatically generate karta hai primary key ki value
    // GenerationType.IDENTITY means database ka auto-increment feature use hoga
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // id - Transaction ki unique identifier (Long type use kiya gaya hai)
    private Long id;

    // ========== ORDER ID ==========
    // @Column specifies column details
    // name = "order_id" - database column name
    // unique = true - duplicate order IDs allowed nahi hain
    // nullable = false - yeh field required hai (NULL nahi ho sakta)
    @Column(name = "order_id", unique = true, nullable = false)
    // orderId - Unique order identifier (e.g., "ORD1234567890")
    private String orderId;

    // ========== TRANSACTION ID ==========
    // @Column with name and unique constraint
    // transaction_id column unique hona chahiye
    @Column(name = "transaction_id", unique = true)
    // transactionId - Payment gateway se milne wala unique transaction ID
    private String transactionId;

    // ========== PRODUCT ID ==========
    @Column(name = "product_id")
    // productId - Kaun sa product purchase kiya gaya (foreign key to product table)
    private Long productId;

    // ========== PRODUCT NAME ==========
    @Column(name = "product_name")
    // productName - Product ka naam (denormalized for quick access)
    private String productName;

    // ========== AMOUNT ==========
    @Column(name = "amount")
    // amount - Total payment amount (price * quantity)
    private Double amount;

    // ========== QUANTITY ==========
    @Column(name = "quantity")
    // quantity - Kitne units purchase kiye
    private Integer quantity;

    // ========== USER ID ==========
    @Column(name = "user_id")
    // userId - Kaun sa user payment kar raha hai (foreign key to user table)
    private Long userId;

    // ========== PAYMENT STATUS ==========
    @Column(name = "status")
    // status - Payment ki current status
    // Possible values: PENDING, SUCCESS, FAILED
    private String status; 

    // ========== PAYMENT METHOD ==========
    @Column(name = "payment_method")
    // paymentMethod - Kis method se payment kiya gaya
    // Possible values: CREDIT_CARD, UPI, DEBIT_CARD, NET_BANKING, etc.
    private String paymentMethod; 

    // ========== CARD LAST FOUR DIGITS ==========
    @Column(name = "card_last_four")
    // cardLastFour - Credit/debit card ke last 4 digits (security ke liye store karte hain)
    private String cardLastFour;

    // ========== CREATED AT TIMESTAMP ==========
    @Column(name = "created_at")
    // @Temporal annotation date/time values ko format karne ke liye
    // TemporalType.TIMESTAMP means date + time both store hoga
    @Temporal(TemporalType.TIMESTAMP)
    // createdAt - Transaction kab create hua
    private Date createdAt;

    // ========== UPDATED AT TIMESTAMP ==========
    @Column(name = "updated_at")
    @Temporal(TemporalType.TIMESTAMP)
    // updatedAt - Transaction kab update hua (e.g., status change)
    private Date updatedAt;

    // ========== PAYMENT RESPONSE (FULL) ==========
    @Column(name = "payment_response", length = 1000)
    // paymentResponse - Payment gateway se mila full response JSON format mein
    // length = 1000 means VARCHAR(1000) in database
    private String paymentResponse; // Store full response as JSON for debugging/audit

    // ========== CONSTRUCTORS ==========
    // Default constructor - JPA ke liye required hai
    public PaymentTransaction() {
        // createdAt automatically set karo current date se
        this.createdAt = new Date();
    }

    // ========== GETTERS AND SETTERS ==========
    // Saare fields ke liye getter aur setter methods
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getCardLastFour() { return cardLastFour; }
    public void setCardLastFour(String cardLastFour) { this.cardLastFour = cardLastFour; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }

    public String getPaymentResponse() { return paymentResponse; }
    public void setPaymentResponse(String paymentResponse) { this.paymentResponse = paymentResponse; }
}