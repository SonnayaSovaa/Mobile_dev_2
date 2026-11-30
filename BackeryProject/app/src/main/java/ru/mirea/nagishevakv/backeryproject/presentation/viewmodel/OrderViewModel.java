package ru.mirea.nagishevakv.backeryproject.presentation.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import java.util.List;
import ru.mirea.nagishevakv.backeryproject.data.repository.OrderRepositoryImpl;
import ru.mirea.nagishevakv.backeryproject.domain.model.Order;
import ru.mirea.nagishevakv.backeryproject.domain.repository.OrderRepository;
import ru.mirea.nagishevakv.backeryproject.domain.usecase.CreateOrderUseCase;
import ru.mirea.nagishevakv.backeryproject.domain.usecase.GetOrdersUseCase;

public class OrderViewModel extends AndroidViewModel {
    private final OrderRepository repository;
    private final GetOrdersUseCase getOrdersUseCase;
    private final CreateOrderUseCase createOrderUseCase;

    public OrderViewModel(@NonNull Application application) {
        super(application);
        this.repository = OrderRepositoryImpl.getInstance(application);
        this.getOrdersUseCase = new GetOrdersUseCase(repository);
        this.createOrderUseCase = new CreateOrderUseCase(repository);
    }

    public LiveData<List<Order>> getOrders() { return getOrdersUseCase.execute(); }
    public void checkout(double cost, int itemCount, String desc, String city) {
        createOrderUseCase.execute(cost, itemCount, desc, city);
    }
}
