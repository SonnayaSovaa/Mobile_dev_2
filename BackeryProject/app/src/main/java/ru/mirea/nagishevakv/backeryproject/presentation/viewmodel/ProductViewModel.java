package ru.mirea.nagishevakv.backeryproject.presentation.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import ru.mirea.nagishevakv.backeryproject.data.repository.CategoryRepositoryImpl;
import ru.mirea.nagishevakv.backeryproject.data.repository.ProductRepositoryImpl;
import ru.mirea.nagishevakv.backeryproject.domain.model.Category;
import ru.mirea.nagishevakv.backeryproject.domain.model.Product;
import ru.mirea.nagishevakv.backeryproject.domain.repository.CategoryRepository;
import ru.mirea.nagishevakv.backeryproject.domain.repository.ProductRepository;
import ru.mirea.nagishevakv.backeryproject.domain.usecase.GetCartUseCase;
import ru.mirea.nagishevakv.backeryproject.domain.usecase.GetCategoriesUseCase;
import ru.mirea.nagishevakv.backeryproject.domain.usecase.GetProductsUseCase;
import ru.mirea.nagishevakv.backeryproject.domain.usecase.ManageCartUseCase;

public class ProductViewModel extends AndroidViewModel {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final GetProductsUseCase getProductsUseCase;
    private final GetCategoriesUseCase getCategoriesUseCase;
    private final GetCartUseCase getCartUseCase;
    private final ManageCartUseCase manageCartUseCase;

    private final MutableLiveData<Product> selectedProduct = new MutableLiveData<>();
    private final MutableLiveData<String> nameFilter = new MutableLiveData<>("");
    private final MutableLiveData<Double> maxPriceFilter = new MutableLiveData<>(Double.MAX_VALUE);
    private final MutableLiveData<Integer> categoryFilter = new MutableLiveData<>(-1);
    
    private final MutableLiveData<Integer> discountCategoryId = new MutableLiveData<>(-1);
    private final MutableLiveData<String> discountKeyword = new MutableLiveData<>("");

    private final MediatorLiveData<List<Product>> filteredProducts = new MediatorLiveData<>();
    private final LiveData<List<Product>> productsSource;

    public ProductViewModel(@NonNull Application application) {
        super(application);
        this.productRepository = ProductRepositoryImpl.getInstance(application);
        this.categoryRepository = CategoryRepositoryImpl.getInstance();
        this.getProductsUseCase = new GetProductsUseCase(productRepository);
        this.getCategoriesUseCase = new GetCategoriesUseCase(categoryRepository);
        this.getCartUseCase = new GetCartUseCase(productRepository);
        this.manageCartUseCase = new ManageCartUseCase(productRepository);

        this.productsSource = getProductsUseCase.execute();
        filteredProducts.addSource(productsSource, products -> applyFilters());
        filteredProducts.addSource(nameFilter, filter -> applyFilters());
        filteredProducts.addSource(maxPriceFilter, filter -> applyFilters());
        filteredProducts.addSource(categoryFilter, filter -> applyFilters());
    }

    private void applyFilters() {
        List<Product> products = productsSource.getValue();
        if (products == null) return;

        String name = nameFilter.getValue() != null ? nameFilter.getValue().toLowerCase() : "";
        double price = maxPriceFilter.getValue() != null ? maxPriceFilter.getValue() : Double.MAX_VALUE;
        int catId = categoryFilter.getValue() != null ? categoryFilter.getValue() : -1;

        List<Product> result = products.stream()
                .filter(p -> p.getName().toLowerCase().contains(name))
                .filter(p -> p.getPrice() <= price)
                .filter(p -> catId == -1 || p.getCategoryId() == catId)
                .collect(Collectors.toList());
        
        filteredProducts.setValue(result);
    }

    public LiveData<List<Product>> getProducts() { return filteredProducts; }
    public LiveData<List<Category>> getCategories() { return getCategoriesUseCase.execute(); }
    public LiveData<Product> getSelectedProduct() { return selectedProduct; }
    public void selectProduct(Product product) { selectedProduct.setValue(product); }
    
    public void setNameFilter(String name) { nameFilter.setValue(name); }
    public void setMaxPriceFilter(Double price) { maxPriceFilter.setValue(price == null ? Double.MAX_VALUE : price); }
    public void setCategoryFilter(int categoryId) { categoryFilter.setValue(categoryId); }
    public LiveData<Integer> getCategoryFilter() { return categoryFilter; }

    public void setDiscount(int categoryId, String keyword) {
        discountCategoryId.setValue(categoryId);
        discountKeyword.setValue(keyword);
    }
    public LiveData<Integer> getDiscountCategoryId() { return discountCategoryId; }
    public LiveData<String> getDiscountKeyword() { return discountKeyword; }

    public void addToCart(Product product) { manageCartUseCase.add(product); }
    public void removeFromCart(Product product) { manageCartUseCase.remove(product); }
    public void clearCart() { manageCartUseCase.clear(); }
    public LiveData<Map<Product, Integer>> getCartItems() { return getCartUseCase.execute(); }
}
