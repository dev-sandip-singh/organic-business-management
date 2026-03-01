// ===== USER DASHBOARD JAVASCRIPT =====
// Yeh file user dashboard ke saare interactive features handle karti hai:
// - Product search functionality
// - Image fallback handling
// - Toast notifications
// - Mobile sidebar toggle
// - Tooltips
// - Buy now confirmation

// Store all products data in global arrays for search functionality
let allProducts = [];        // Saare products store honge yahan
let filteredProducts = [];   // Filtered products search ke baad

// Wait for DOM to load - jab poora page load ho jaye tab yeh code chale
document.addEventListener('DOMContentLoaded', function() {
    console.log('✅ User Dashboard JS loaded');
    
    // Small delay to ensure DOM is fully rendered (100ms delay)
    setTimeout(function() {
        // Store all products data
        collectProductsData();
        
        // Initialize all features
        initializeSearch();              // Search functionality
        initializeImageFallback();       // Image error handling
        initializeProductHover();        // Hover effects on product cards
        initializeSidebarToggle();       // Mobile menu toggle
        initializeTooltips();            // Tooltip initialization
        initializeBuyButtons();          // Buy now button confirmation
        
        console.log('✅ All features initialized');
    }, 100);
});

// ===== COLLECT ALL PRODUCTS DATA =====
// Product cards se data extract karta hai aur allProducts array mein store karta hai
function collectProductsData() {
    const productCards = document.querySelectorAll('.product-card');
    allProducts = [];
    
    console.log('🔍 Found product cards:', productCards.length);
    
    if (productCards.length === 0) {
        console.warn('⚠️ No product cards found!');
        return;
    }
    
    productCards.forEach((card, index) => {
        // Get data attributes with fallbacks (agar attribute nahi hai to alternative)
        const productId = card.getAttribute('data-product-id') || `product-${index}`;
        const productName = card.getAttribute('data-product-name') || 
                           card.querySelector('h4')?.textContent?.trim() || 
                           'Unknown Product';
        const productCategory = card.getAttribute('data-product-category') || 
                               card.querySelector('.product-category')?.textContent?.trim() || 
                               'Organic Tea';
        
        // Product object create karo
        const product = {
            id: productId,
            name: productName.toLowerCase(),        // Search ke liye lowercase
            category: productCategory.toLowerCase(), // Search ke liye lowercase
            originalName: productName,               // Original name for display
            originalCategory: productCategory,       // Original category for display
            element: card                             // DOM element reference
        };
        
        allProducts.push(product);
        
        // Add data attributes if missing (for debugging)
        if (!card.hasAttribute('data-product-name')) {
            card.setAttribute('data-product-name', productName);
        }
        if (!card.hasAttribute('data-product-category')) {
            card.setAttribute('data-product-category', productCategory);
        }
    });
    
    console.log(`📦 Loaded ${allProducts.length} products`);
}

// ===== SEARCH FUNCTIONALITY =====
// Product search ka main functionality
function initializeSearch() {
    const searchInput = document.getElementById('searchInput');
    const searchBtn = document.getElementById('searchBtn');
    const clearBtn = document.getElementById('clearSearchBtn');
    const searchLoader = document.getElementById('searchLoader');
    const resultsInfo = document.getElementById('searchResultsInfo');
    const resultsCount = document.getElementById('resultsCount');
    const emptyState = document.getElementById('emptyState');
    
    if (!searchInput || !searchBtn) {
        console.error('❌ Search elements not found!');
        return;
    }
    
    console.log('🔧 Search initialized');
    
    // Search on button click
    searchBtn.addEventListener('click', function() {
        performSearch();
    });
    
    // Search on Enter key
    searchInput.addEventListener('keypress', function(e) {
        if (e.key === 'Enter') {
            e.preventDefault();  // Default form submit rokdo
            performSearch();
        }
    });
    
    // Clear search button click handler
    if (clearBtn) {
        clearBtn.addEventListener('click', function() {
            resetSearch();
        });
    }
    
    // Perform search function - actual search logic
    function performSearch() {
        const keyword = searchInput.value.trim();
        
        if (!keyword) {
            showToast('Please enter a search term', 'warning');
            return;
        }
        
        const keywordLower = keyword.toLowerCase();
        
        // Show loading spinner
        if (searchLoader) searchLoader.style.display = 'block';
        searchBtn.disabled = true;  // Double search rokne ke liye
        
        // Small delay for UX (300ms) - loading effect ke liye
        setTimeout(() => {
            // Filter products - name ya category mein keyword match karo
            filteredProducts = allProducts.filter(product => {
                return product.name.includes(keywordLower) || 
                       product.category.includes(keywordLower);
            });
            
            // Hide all products first
            allProducts.forEach(p => {
                p.element.style.display = 'none';
            });
            
            // Show filtered products
            filteredProducts.forEach(p => {
                p.element.style.display = 'flex';
            });
            
            // Update UI
            if (searchLoader) searchLoader.style.display = 'none';
            searchBtn.disabled = false;  // Button re-enable karo
            
            // Show results info
            if (filteredProducts.length > 0) {
                // Products found
                if (resultsCount) {
                    resultsCount.textContent = `Found ${filteredProducts.length} product${filteredProducts.length > 1 ? 's' : ''} matching "${keyword}"`;
                }
                if (resultsInfo) {
                    resultsInfo.style.display = 'flex';
                }
                if (clearBtn) {
                    clearBtn.style.display = 'inline-block';
                }
                if (emptyState) {
                    emptyState.style.display = 'none';
                }
                
                showToast(`Found ${filteredProducts.length} products`, 'success');
            } else {
                // No results found
                if (resultsCount) {
                    resultsCount.textContent = `No products found matching "${keyword}"`;
                }
                if (resultsInfo) {
                    resultsInfo.style.display = 'flex';
                }
                if (clearBtn) {
                    clearBtn.style.display = 'inline-block';
                }
                
                // Show empty state with search term
                if (emptyState) {
                    emptyState.style.display = 'block';
                    emptyState.innerHTML = `
                        <i class="fas fa-search"></i>
                        <p>No products found matching "${keyword}"</p>
                        <button class="btn-custom" onclick="resetSearch()">Show All Products</button>
                    `;
                }
                
                showToast('No products found', 'info');
            }
            
            console.log(`🔍 Search for "${keyword}" found ${filteredProducts.length} products`);
        }, 300);  // 300ms delay
    }
}

// ===== RESET SEARCH =====
// Search clear karke saare products show karo
function resetSearch() {
    const searchInput = document.getElementById('searchInput');
    const clearBtn = document.getElementById('clearSearchBtn');
    const resultsInfo = document.getElementById('searchResultsInfo');
    const emptyState = document.getElementById('emptyState');
    
    // Clear search input
    if (searchInput) searchInput.value = '';
    
    // Show all products
    allProducts.forEach(p => {
        p.element.style.display = 'flex';
    });
    
    // Hide results info
    if (resultsInfo) resultsInfo.style.display = 'none';
    if (clearBtn) clearBtn.style.display = 'none';
    
    // Restore original empty state
    if (emptyState) {
        emptyState.style.display = 'none';
        emptyState.innerHTML = `
            <i class="fas fa-box-open"></i>
            <p>No products available at the moment. Check back soon!</p>
        `;
    }
    
    showToast('Showing all products', 'info');
    console.log('🔄 Search reset - showing all products');
}

// ===== IMAGE FALLBACK =====
// Agar image load nahi hoti to default image dikhao
function initializeImageFallback() {
    const images = document.querySelectorAll('.product-image img');
    
    images.forEach(img => {
        // Check if image already failed to load
        if (img.complete && img.naturalHeight === 0) {
            img.src = 'https://images.unsplash.com/photo-1564890369478-c89ca6d9cde9?w=500';
        }
        
        // Add error handler for future errors
        img.addEventListener('error', function() {
            this.src = 'https://images.unsplash.com/photo-1564890369478-c89ca6d9cde9?w=500';
            console.log('🖼️ Image fallback used for:', this.alt);
        });
    });
}

// ===== PRODUCT HOVER EFFECTS =====
// Product cards par hover effect
function initializeProductHover() {
    const productCards = document.querySelectorAll('.product-card');
    
    productCards.forEach(card => {
        card.addEventListener('mouseenter', function() {
            this.style.transform = 'translateY(-10px)';  // Lift up
            this.style.boxShadow = '0 15px 40px rgba(0,0,0,0.1)';  // Shadow effect
        });
        
        card.addEventListener('mouseleave', function() {
            this.style.transform = 'translateY(0)';  // Back to normal
            this.style.boxShadow = '0 5px 20px rgba(0,0,0,0.05)';  // Original shadow
        });
    });
}

// ===== SIDEBAR TOGGLE (for mobile) =====
// Mobile devices ke liye sidebar toggle button
function initializeSidebarToggle() {
    if (window.innerWidth <= 992) {
        const sidebar = document.querySelector('.dashboard-sidebar');
        
        if (sidebar) {
            // Check if button already exists (avoid duplicates)
            if (document.querySelector('.mobile-menu-btn')) return;
            
            // Create mobile menu button
            const toggleBtn = document.createElement('button');
            toggleBtn.className = 'mobile-menu-btn';
            toggleBtn.innerHTML = '<i class="fas fa-bars"></i>';  // Hamburger icon
            toggleBtn.style.cssText = `
                position: fixed;
                top: 20px;
                left: 20px;
                z-index: 1001;
                background: #2E7D32;
                color: white;
                border: none;
                border-radius: 8px;
                padding: 10px 15px;
                cursor: pointer;
                box-shadow: 0 2px 10px rgba(0,0,0,0.2);
                display: block;
            `;
            
            document.body.appendChild(toggleBtn);
            
            // Toggle sidebar on button click
            toggleBtn.addEventListener('click', function() {
                sidebar.classList.toggle('show');
            });
            
            // Click outside to close sidebar
            document.addEventListener('click', function(e) {
                if (!sidebar.contains(e.target) && !toggleBtn.contains(e.target)) {
                    sidebar.classList.remove('show');
                }
            });
        }
    }
}

// ===== TOOLTIPS =====
// Custom tooltip initialization
function initializeTooltips() {
    const tooltipElements = document.querySelectorAll('[data-tooltip]');
    
    tooltipElements.forEach(el => {
        el.addEventListener('mouseenter', showTooltip);
        el.addEventListener('mouseleave', hideTooltip);
    });
}

// Show tooltip on hover
function showTooltip(e) {
    const tooltip = document.createElement('div');
    tooltip.className = 'tooltip';
    tooltip.textContent = e.target.getAttribute('data-tooltip');
    tooltip.style.cssText = `
        position: absolute;
        background: #333;
        color: white;
        padding: 5px 10px;
        border-radius: 4px;
        font-size: 12px;
        z-index: 10000;
        pointer-events: none;
        white-space: nowrap;
    `;
    
    document.body.appendChild(tooltip);
    
    // Position tooltip above element
    const rect = e.target.getBoundingClientRect();
    tooltip.style.top = rect.top - tooltip.offsetHeight - 5 + window.scrollY + 'px';
    tooltip.style.left = rect.left + (rect.width - tooltip.offsetWidth) / 2 + 'px';
    
    // Store reference to remove later
    e.target._tooltip = tooltip;
}

// Hide tooltip on mouse leave
function hideTooltip(e) {
    if (e.target._tooltip) {
        e.target._tooltip.remove();
        delete e.target._tooltip;
    }
}

// ===== TOAST NOTIFICATIONS =====
// Show toast notifications (success, error, warning, info)
function showToast(message, type = 'info', duration = 3000) {
    const container = document.getElementById('toastContainer');
    if (!container) {
        console.warn('Toast container not found');
        return;
    }
    
    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    
    // Choose icon based on type
    const icon = {
        'success': 'fa-check-circle',
        'error': 'fa-exclamation-circle',
        'warning': 'fa-exclamation-triangle',
        'info': 'fa-info-circle'
    }[type] || 'fa-info-circle';
    
    toast.innerHTML = `
        <i class="fas ${icon}"></i>
        <span class="toast-message">${message}</span>
        <button class="toast-close" onclick="this.remove()">
            <i class="fas fa-times"></i>
        </button>
    `;
    
    container.appendChild(toast);
    
    // Auto remove after duration
    setTimeout(() => {
        if (toast.parentElement) {
            toast.style.animation = 'fadeOut 0.3s ease';
            setTimeout(() => {
                if (toast.parentElement) {
                    toast.remove();
                }
            }, 300);
        }
    }, duration);
}

// ===== DEBOUNCE FUNCTION =====
// Performance optimization - function ko throttle karta hai
// Jaise search input ke liye useful hai
function debounce(func, wait) {
    let timeout;
    return function executedFunction(...args) {
        const later = () => {
            clearTimeout(timeout);
            func(...args);
        };
        clearTimeout(timeout);
        timeout = setTimeout(later, wait);
    };
}

// ===== BUY NOW CONFIRMATION =====
// Buy now button par confirmation dialog
function initializeBuyButtons() {
    const buyButtons = document.querySelectorAll('.btn-buy-now');
    
    buyButtons.forEach(btn => {
        btn.addEventListener('click', function(e) {
            if (!confirm('🛒 Proceed to payment?')) {
                e.preventDefault();  // Cancel navigation if user says no
                return;
            }
            showToast('Redirecting to payment gateway...', 'info');
        });
    });
}

// ===== ERROR HANDLING =====
// Global error handler
window.addEventListener('error', function(e) {
    console.error('❌ Global error:', e.message);
    showToast('Something went wrong. Please try again.', 'error');
});

// ===== NETWORK STATUS =====
// Online/offline detection
window.addEventListener('online', function() {
    showToast('📶 Back online!', 'success');
});

window.addEventListener('offline', function() {
    showToast('📶 You are offline. Check connection.', 'warning');
});

// Export functions to global scope (so HTML mein onclick use kar sakein)
window.showToast = showToast;
window.debounce = debounce;
window.resetSearch = resetSearch;