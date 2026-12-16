package com.earringboutique;

import com.earringboutique.model.CustomerAddress;
import com.earringboutique.model.CustomerOrder;
import com.earringboutique.model.CustomerUser;
import com.earringboutique.model.OrderItem;
import com.earringboutique.model.OrderStatus;
import com.earringboutique.model.PaymentMethod;
import com.earringboutique.model.Role;
import com.earringboutique.repository.CustomerAddressRepository;
import com.earringboutique.repository.CustomerOrderRepository;
import com.earringboutique.repository.CustomerUserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@DataJpaTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:persistence_test;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.sql.init.mode=never",
        "spring.flyway.enabled=false"
})
class DatabasePersistenceIntegrationTests {
    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CustomerUserRepository userRepository;

    @Autowired
    private CustomerAddressRepository addressRepository;

    @Autowired
    private CustomerOrderRepository orderRepository;

    @Test
    void persistsCustomerAddressAndOrderAcrossEntityManagerClear() {
        CustomerUser user = new CustomerUser();
        user.setName("Persistent Customer");
        user.setEmail("persistent@example.com");
        user.setPasswordHash("bcrypt-test-value");
        user.setRole(Role.CUSTOMER);
        user.setEnabled(true);
        userRepository.saveAndFlush(user);

        CustomerAddress address = new CustomerAddress();
        address.setCustomer(user);
        address.setFullName("Persistent Customer");
        address.setPhone("9876543210");
        address.setAddressLineOne("12 Persistence Lane");
        address.setCity("Chennai");
        address.setState("Tamil Nadu");
        address.setPincode("600001");
        address.setDefault(true);
        addressRepository.saveAndFlush(address);

        CustomerOrder order = new CustomerOrder();
        order.setOrderNumber("LSPERSIST100");
        order.setCustomer(user);
        order.setShippingAddress(address);
        order.setPaymentMethod(PaymentMethod.COD);
        order.setStatus(OrderStatus.CONFIRMED);
        order.setAmountPaise(89900);
        order.setSubtotalPaise(89900);
        order.setDeliveryPaise(0);
        order.setCustomerName("Persistent Customer");
        order.setCustomerEmail("persistent@example.com");
        order.setCustomerPhone("9876543210");
        order.setAddress("12 Persistence Lane");
        order.setCity("Chennai");
        order.setState("Tamil Nadu");
        order.setPincode("600001");

        OrderItem item = new OrderItem();
        item.setProductId(1L);
        item.setProductName("Rosy Pearl Drop Earrings");
        item.setQuantity(1);
        item.setUnitPricePaise(89900);
        order.addItem(item);
        orderRepository.saveAndFlush(order);

        entityManager.clear();

        CustomerUser reloadedUser = userRepository.findByEmail("persistent@example.com").orElseThrow();
        CustomerAddress reloadedAddress =
                addressRepository.findByCustomerOrderByIsDefaultDescIdAsc(reloadedUser).get(0);
        CustomerOrder reloadedOrder =
                orderRepository.findByCustomerIdOrderByCreatedAtDesc(reloadedUser.getId()).get(0);

        assertEquals("Persistent Customer", reloadedUser.getName());
        assertEquals("12 Persistence Lane", reloadedAddress.getAddressLineOne());
        assertEquals("LSPERSIST100", reloadedOrder.getOrderNumber());
        assertEquals(1, reloadedOrder.getItems().size());
        assertNotNull(reloadedOrder.getShippingAddress());
    }
}
