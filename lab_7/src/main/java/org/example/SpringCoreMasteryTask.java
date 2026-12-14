package org.example;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.*;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.MapPropertySource;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class SpringCoreMasteryTask {

    public static void main(String[] args) {
        SpringCoreMasteryTask lab = new SpringCoreMasteryTask();

        System.out.println("Task 1: Dependency Injection & Qualifiers");
        lab.task1_DependencyInjectionAndQualifiers();

        System.out.println("\nTask 2: Bean Scopes & ObjectProvider");
        lab.task2_BeanScopesAndLookup();

        System.out.println("\nTask 3: Bean Lifecycle & BeanPostProcessor");
        lab.task3_BeanLifecycleAndPostProcessor();

        System.out.println("\nTask 4: Properties & SpEL");
        lab.task4_ExternalizedPropertiesAndSpEL();

        System.out.println("\nTask 5: Application Events & @EventListener");
        lab.task5_ApplicationEventsAndListeners();
    }

    // Завдання 1
    public void task1_DependencyInjectionAndQualifiers() {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
        context.register(Task1Config.class);
        context.refresh();

        NotificationDispatcher dispatcher = context.getBean(NotificationDispatcher.class);
        dispatcher.dispatch("Системне оновлення о 23:00");

        context.close();
    }

    // Завдання 2
    public void task2_BeanScopesAndLookup() {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(Task2Config.class)) {

            PaymentGateway gateway = context.getBean(PaymentGateway.class);

            // PaymentGateway - singleton: той самий екземпляр
            System.out.println("PaymentGateway singleton: "
                    + (gateway == context.getBean(PaymentGateway.class)));

            // Кожен виклик отримує новий prototype-токен з іншим UUID
            gateway.processPayment(100.00);
            gateway.processPayment(250.50);
            gateway.processPayment(999.99);

            // Явна перевірка, що UUID різні
            TransactionToken t1 = context.getBean(TransactionToken.class);
            TransactionToken t2 = context.getBean(TransactionToken.class);
            System.out.println("Токени різні об'єкти: " + (t1 != t2));
            System.out.println("UUID різні: " + !t1.getTokenId().equals(t2.getTokenId()));
        }
    }

    // Завдання 3
    public void task3_BeanLifecycleAndPostProcessor() {
        AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(Task3Config.class);

        DatabaseConnectionPool pool = context.getBean(DatabaseConnectionPool.class);
        pool.executeQuery("SELECT * FROM users");

        System.out.println("--- Закриття контексту ---");
        context.close();
    }

    // Завдання 4
    public void task4_ExternalizedPropertiesAndSpEL() {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();

        context.getEnvironment().getPropertySources().addFirst(
                new MapPropertySource("labProperties", Map.of("app.cluster.name", "alpha-cluster")));

        context.register(Task4Config.class);
        context.refresh();

        SystemConfigPrinter printer = context.getBean(SystemConfigPrinter.class);
        printer.printConfiguration();

        context.close();
    }

    // Завдання 5
    public void task5_ApplicationEventsAndListeners() {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(Task5Config.class)) {

            OrderPlacementService service = context.getBean(OrderPlacementService.class);

            service.placeOrder("ORD-1", 500.00, false);   // тільки Inventory
            service.placeOrder("ORD-2", 1500.00, true);   // Inventory + VIP
            service.placeOrder("ORD-3", 2000.00, false);  // тільки Inventory (не priority)
            service.placeOrder("ORD-4", 1000.00, true);   // тільки Inventory (сума не > 1000)
        }
    }

    public interface MessageSender {
        void send(String message);
    }

    @Component("emailSender")
    @Primary
    public static class EmailSender implements MessageSender {
        @Override
        public void send(String message) {
            System.out.println("[EmailSender] Надіслано повідомлення: " + message);
        }
    }

    @Component("smsSender")
    public static class SmsSender implements MessageSender {
        @Override
        public void send(String message) {
            System.out.println("[SmsSender] Надіслано повідомлення: " + message);
        }
    }

    @Service
    public static class NotificationDispatcher {
        private final MessageSender primarySender;
        private final MessageSender smsSender;
        private final List<MessageSender> allSenders;

        public NotificationDispatcher(
                MessageSender primarySender,
                @Qualifier("smsSender") MessageSender smsSender,
                List<MessageSender> allSenders) {
            this.primarySender = primarySender;
            this.smsSender = smsSender;
            this.allSenders = allSenders;
        }

        public void dispatch(String message) {
            primarySender.send("[Primary] " + message);
            smsSender.send("[Qualifier] " + message);
            for (MessageSender sender : allSenders) {
                sender.send("[AllSenders] " + message);
            }
        }
    }

    @Configuration
    @Import({EmailSender.class, SmsSender.class, NotificationDispatcher.class})
    public static class Task1Config {
    }

    // --- Компоненти для Завдання 2: Bean Scopes & ObjectProvider ---

    @Component
    @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    public static class TransactionToken {
        private final UUID tokenId = UUID.randomUUID();

        public UUID getTokenId() {
            return tokenId;
        }
    }

    @Service
    public static class PaymentGateway {
        private final ObjectProvider<TransactionToken> tokenProvider;

        public PaymentGateway(ObjectProvider<TransactionToken> tokenProvider) {
            this.tokenProvider = tokenProvider;
        }

        public void processPayment(double amount) {
            TransactionToken token = tokenProvider.getObject();
            System.out.printf("[PaymentGateway] Платіж на суму %.2f | Згенерований Token UUID: %s%n",
                    amount, token.getTokenId());
        }
    }

    @Configuration
    @Import({TransactionToken.class, PaymentGateway.class})
    public static class Task2Config {
    }

    // --- Компоненти для Завдання 3: Bean Lifecycle & BeanPostProcessor ---

    @Component
    public static class DatabaseConnectionPool implements InitializingBean, DisposableBean {

        public DatabaseConnectionPool() {
            System.out.println("[1. Constructor] Виклик конструктора DatabaseConnectionPool");
        }

        @PostConstruct
        public void initPostConstruct() {
            System.out.println("[3. @PostConstruct] Ініціалізація пулу з'єднань");
        }

        @Override
        public void afterPropertiesSet() {
            System.out.println("[4. InitializingBean] Виклик afterPropertiesSet()");
        }

        public void executeQuery(String query) {
            System.out.println("[Ready] Виконання SQL-запиту: " + query);
        }

        @PreDestroy
        public void cleanupPreDestroy() {
            System.out.println("[6. @PreDestroy] Закриття активних сесій пулу");
        }

        @Override
        public void destroy() {
            System.out.println("[7. DisposableBean] Виклик destroy()");
        }
    }

    @Component
    public static class LifecycleAuditPostProcessor implements BeanPostProcessor {

        @Override
        public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
            if (bean instanceof DatabaseConnectionPool) {
                System.out.println("[2. BeanPostProcessor] postProcessBeforeInitialization -> " + beanName);
            }
            return bean;
        }

        @Override
        public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
            if (bean instanceof DatabaseConnectionPool) {
                System.out.println("[5. BeanPostProcessor] postProcessAfterInitialization -> " + beanName);
            }
            return bean;
        }
    }

    @Configuration
    @Import({DatabaseConnectionPool.class, LifecycleAuditPostProcessor.class})
    public static class Task3Config {
    }

    // --- Компоненти для Завдання 4: Externalized Properties & SpEL ---

    @Component
    public static class SystemConfigPrinter {

        @Value("${app.cluster.name}")
        private String clusterName;

        @Value("${app.retry.max:3}")
        private int maxRetries;

        @Value("#{T(java.lang.Runtime).getRuntime().availableProcessors() * 2}")
        private int computedWorkerThreads;

        @Value("#{systemProperties['os.name']}")
        private String operatingSystem;

        public void printConfiguration() {
            System.out.println("[SystemConfigPrinter] Cluster Name: " + clusterName);
            System.out.println("[SystemConfigPrinter] Max Retries (default=3): " + maxRetries);
            System.out.println("[SystemConfigPrinter] Computed Worker Threads (SpEL): " + computedWorkerThreads);
            System.out.println("[SystemConfigPrinter] OS Name (SpEL): " + operatingSystem);
        }
    }

    @Configuration
    @Import({SystemConfigPrinter.class})
    public static class Task4Config {
    }

    // --- Компоненти для Завдання 5: Application Events & @EventListener ---

    public record OrderPlacedEvent(String orderId, double amount, boolean priority) {
    }

    @Service
    public static class OrderPlacementService {
        private final ApplicationEventPublisher eventPublisher;

        public OrderPlacementService(ApplicationEventPublisher eventPublisher) {
            this.eventPublisher = eventPublisher;
        }

        public void placeOrder(String orderId, double amount, boolean priority) {
            System.out.printf("[OrderPlacementService] Публікація події для замовлення %s (сума: %.2f, priority: %b)%n",
                    orderId, amount, priority);
            eventPublisher.publishEvent(new OrderPlacedEvent(orderId, amount, priority));
        }
    }

    @Component
    public static class InventoryReservationListener {
        @EventListener
        public void handleOrderPlaced(OrderPlacedEvent event) {
            System.out.println("[InventoryReservationListener] Резервування товарів на складі для замовлення: "
                    + event.orderId());
        }
    }

    @Component
    public static class VipAuditListener {
        @EventListener(condition = "#event.priority() && #event.amount() > 1000.0")
        public void handleVipOrder(OrderPlacedEvent event) {
            System.out.printf("[VipAuditListener] Зафіксовано пріоритетне VIP-замовлення %s на суму %.2f%n",
                    event.orderId(), event.amount());
        }
    }

    @Configuration
    @Import({OrderPlacementService.class, InventoryReservationListener.class, VipAuditListener.class})
    public static class Task5Config {
    }
}