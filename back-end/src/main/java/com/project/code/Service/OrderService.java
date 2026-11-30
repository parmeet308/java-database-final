package com.project.code.Service;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.code.Model.Customer;
import com.project.code.Model.Inventory;
import com.project.code.Model.OrderDetails;
import com.project.code.Model.OrderItem;
import com.project.code.Model.PlaceOrderRequestDTO;
import com.project.code.Model.Product;
import com.project.code.Model.PurchaseProductDTO;
import com.project.code.Model.Store;
import com.project.code.Repo.CustomerRepository;
import com.project.code.Repo.InventoryRepository;
import com.project.code.Repo.OrderDetailsRepository;
import com.project.code.Repo.OrderItemRepository;
import com.project.code.Repo.ProductRepository;
import com.project.code.Repo.StoreRepository;

@Service
public class OrderService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private StoreRepository storeRepository;

    @Autowired
    private OrderDetailsRepository orderDetailsRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    // @Transactional: if any step fails (missing store or product, not enough
    // stock), everything saved so far in this order is rolled back.
    @Transactional
    public void saveOrder(PlaceOrderRequestDTO placeOrderRequest) {

        // 1. Retrieve or create the customer
        Customer customer = customerRepository.findByEmail(placeOrderRequest.getCustomerEmail());
        if (customer == null) {
            customer = new Customer();
            customer.setName(placeOrderRequest.getCustomerName());
            customer.setEmail(placeOrderRequest.getCustomerEmail());
            customer.setPhone(placeOrderRequest.getCustomerPhone());
            customer = customerRepository.save(customer);
        }

        // 2. Retrieve the store
        Optional<Store> storeOptional = storeRepository.findById(placeOrderRequest.getStoreId());
        if (storeOptional.isEmpty()) {
            throw new RuntimeException("Store not found with id: " + placeOrderRequest.getStoreId());
        }
        Store store = storeOptional.get();

        // 3. Create and save the order details
        OrderDetails orderDetails = new OrderDetails(
                customer,
                store,
                placeOrderRequest.getTotalPrice(),
                LocalDateTime.now());
        orderDetails = orderDetailsRepository.save(orderDetails);

        // 4. For each purchased product: update inventory and save an order item
        for (PurchaseProductDTO purchase : placeOrderRequest.getPurchaseProduct()) {
            Inventory inventory = inventoryRepository.findByProductIdandStoreId(purchase.getId(), store.getId());
            if (inventory == null) {
                throw new RuntimeException("No inventory for product " + purchase.getId()
                        + " in store " + store.getId());
            }
            if (inventory.getStockLevel() < purchase.getQuantity()) {
                throw new RuntimeException("Not enough stock for product " + purchase.getId()
                        + " in store " + store.getId());
            }
            inventory.setStockLevel(inventory.getStockLevel() - purchase.getQuantity());
            inventoryRepository.save(inventory);

            Product product = productRepository.findByid(purchase.getId());
            if (product == null) {
                throw new RuntimeException("Product not found with id: " + purchase.getId());
            }

            OrderItem orderItem = new OrderItem(orderDetails, product, purchase.getQuantity(), purchase.getPrice());
            orderItemRepository.save(orderItem);
        }
    }
}
