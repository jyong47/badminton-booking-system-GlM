package com.badminton.booking.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ configuration for message queues
 */
@Configuration
public class RabbitMQConfig {

    // Exchange names
    public static final String EMAIL_EXCHANGE = "email-exchange";
    public static final String PAYMENT_EXCHANGE = "payment-exchange";
    public static final String DLQ_EXCHANGE = "dlq-exchange";

    // Queue names
    public static final String BOOKING_CONFIRMATION_QUEUE = "email.booking.confirmation";
    public static final String BOOKING_CANCELLED_QUEUE = "email.booking.cancelled";
    public static final String PAYMENT_FAILED_QUEUE = "email.payment.failed";
    public static final String PAYMENT_PROCESSING_QUEUE = "payment.processing";
    public static final String PAYMENT_COMPLETED_QUEUE = "payment.completed";
    public static final String PAYMENT_STATUS_QUEUE = "payment.failed";

    // Dead letter queue names
    public static final String EMAIL_DLQ = "email.dlq";
    public static final String PAYMENT_DLQ = "payment.dlq";

    // Routing keys
    public static final String BOOKING_CONFIRMED_ROUTING_KEY = "booking.confirmed";
    public static final String BOOKING_CANCELLED_ROUTING_KEY = "booking.cancelled";
    public static final String PAYMENT_FAILED_ROUTING_KEY = "payment.failed";
    public static final String PAYMENT_PROCESSING_ROUTING_KEY = "processing";
    public static final String PAYMENT_COMPLETED_ROUTING_KEY = "completed";
    public static final String PAYMENT_STATUS_ROUTING_KEY = "failed";

    @Value("${app.queue.ttl:60000}") // 1 minute default
    private long queueTTL;

    @Value("${app.queue.retry.max:3}")
    private int maxRetries;

    /**
     * Email topic exchange
     */
    @Bean
    public TopicExchange emailExchange() {
        return new TopicExchange(EMAIL_EXCHANGE, true, false);
    }

    /**
     * Payment direct exchange
     */
    @Bean
    public DirectExchange paymentExchange() {
        return new DirectExchange(PAYMENT_EXCHANGE, true, false);
    }

    /**
     * Dead letter exchange
     */
    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(DLQ_EXCHANGE, true, false);
    }

    // ==================== Email Queues ====================

    /**
     * Booking confirmation email queue
     */
    @Bean
    public Queue bookingConfirmationQueue() {
        return QueueBuilder.durable(BOOKING_CONFIRMATION_QUEUE)
                .withArgument("x-dead-letter-exchange", DLQ_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", EMAIL_DLQ)
                .withArgument("x-message-ttl", queueTTL)
                .build();
    }

    /**
     * Booking cancelled email queue
     */
    @Bean
    public Queue bookingCancelledQueue() {
        return QueueBuilder.durable(BOOKING_CANCELLED_QUEUE)
                .withArgument("x-dead-letter-exchange", DLQ_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", EMAIL_DLQ)
                .withArgument("x-message-ttl", queueTTL)
                .build();
    }

    /**
     * Payment failed email queue
     */
    @Bean
    public Queue paymentFailedQueue() {
        return QueueBuilder.durable(PAYMENT_FAILED_QUEUE)
                .withArgument("x-dead-letter-exchange", DLQ_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", EMAIL_DLQ)
                .withArgument("x-message-ttl", queueTTL)
                .build();
    }

    // ==================== Payment Queues ====================

    /**
     * Payment processing queue
     */
    @Bean
    public Queue paymentProcessingQueue() {
        return QueueBuilder.durable(PAYMENT_PROCESSING_QUEUE)
                .withArgument("x-dead-letter-exchange", DLQ_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", PAYMENT_DLQ)
                .withArgument("x-message-ttl", queueTTL)
                .build();
    }

    /**
     * Payment completed queue
     */
    @Bean
    public Queue paymentCompletedQueue() {
        return QueueBuilder.durable(PAYMENT_COMPLETED_QUEUE)
                .withArgument("x-dead-letter-exchange", DLQ_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", PAYMENT_DLQ)
                .withArgument("x-message-ttl", queueTTL)
                .build();
    }

    /**
     * Payment status/failed queue
     */
    @Bean
    public Queue paymentStatusQueue() {
        return QueueBuilder.durable(PAYMENT_STATUS_QUEUE)
                .withArgument("x-dead-letter-exchange", DLQ_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", PAYMENT_DLQ)
                .withArgument("x-message-ttl", queueTTL)
                .build();
    }

    // ==================== Dead Letter Queues ====================

    /**
     * Email dead letter queue
     */
    @Bean
    public Queue emailDeadLetterQueue() {
        return QueueBuilder.durable(EMAIL_DLQ).build();
    }

    /**
     * Payment dead letter queue
     */
    @Bean
    public Queue paymentDeadLetterQueue() {
        return QueueBuilder.durable(PAYMENT_DLQ).build();
    }

    // ==================== Bindings ====================

    /**
     * Booking confirmation binding
     */
    @Bean
    public Binding bookingConfirmationBinding() {
        return BindingBuilder.bind(bookingConfirmationQueue())
                .to(emailExchange())
                .with(BOOKING_CONFIRMED_ROUTING_KEY);
    }

    /**
     * Booking cancelled binding
     */
    @Bean
    public Binding bookingCancelledBinding() {
        return BindingBuilder.bind(bookingCancelledQueue())
                .to(emailExchange())
                .with(BOOKING_CANCELLED_ROUTING_KEY);
    }

    /**
     * Payment failed email binding
     */
    @Bean
    public Binding paymentFailedEmailBinding() {
        return BindingBuilder.bind(paymentFailedQueue())
                .to(emailExchange())
                .with(PAYMENT_FAILED_ROUTING_KEY);
    }

    /**
     * Payment processing binding
     */
    @Bean
    public Binding paymentProcessingBinding() {
        return BindingBuilder.bind(paymentProcessingQueue())
                .to(paymentExchange())
                .with(PAYMENT_PROCESSING_ROUTING_KEY);
    }

    /**
     * Payment completed binding
     */
    @Bean
    public Binding paymentCompletedBinding() {
        return BindingBuilder.bind(paymentCompletedQueue())
                .to(paymentExchange())
                .with(PAYMENT_COMPLETED_ROUTING_KEY);
    }

    /**
     * Payment status binding
     */
    @Bean
    public Binding paymentStatusBinding() {
        return BindingBuilder.bind(paymentStatusQueue())
                .to(paymentExchange())
                .with(PAYMENT_STATUS_ROUTING_KEY);
    }

    // ==================== Dead Letter Bindings ====================

    /**
     * Email dead letter binding
     */
    @Bean
    public Binding emailDeadLetterBinding() {
        return BindingBuilder.bind(emailDeadLetterQueue())
                .to(deadLetterExchange())
                .with(EMAIL_DLQ);
    }

    /**
     * Payment dead letter binding
     */
    @Bean
    public Binding paymentDeadLetterBinding() {
        return BindingBuilder.bind(paymentDeadLetterQueue())
                .to(deadLetterExchange())
                .with(PAYMENT_DLQ);
    }

    // ==================== Message Converter ====================

    /**
     * JSON message converter
     */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    // ==================== Rabbit Template ====================

    /**
     * Configure RabbitTemplate with publisher confirms
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());

        // Enable publisher confirms
        rabbitTemplate.setConfirmCallback((correlationData, ack, cause) -> {
            if (ack) {
                // Message successfully received by broker
                System.out.println("Message acknowledged by broker");
            } else {
                // Message not received by broker
                System.err.println("Message not acknowledged by broker. Cause: " + cause);
            }
        });

        // Enable publisher returns
        rabbitTemplate.setReturnsCallback(returned -> {
            System.err.println("Message returned: " + returned.getMessage());
            System.err.println("Reply code: " + returned.getReplyCode());
            System.err.println("Reply text: " + returned.getReplyText());
            System.err.println("Exchange: " + returned.getExchange());
            System.err.println("Routing key: " + returned.getRoutingKey());
        });

        // Set mandatory publishing
        rabbitTemplate.setMandatory(true);

        return rabbitTemplate;
    }

    // ==================== Admin Bean (Optional) ====================

    /**
     * RabbitMQ admin for queue/exchange management
     */
    @Bean
    public AmqpAdmin amqpAdmin(ConnectionFactory connectionFactory) {
        return new RabbitAdmin(connectionFactory);
    }
}