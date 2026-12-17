package com.skillon.controller;

import com.skillon.constant.OrderStatus;
import com.skillon.entity.Evaluation;
import com.skillon.entity.Order;
import com.skillon.entity.User;
import com.skillon.service.EvaluationService;
import com.skillon.service.OrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EvaluationControllerTest {
    @Mock
    private OrderService orderService;

    @Mock
    private EvaluationService evaluationService;

    @InjectMocks
    private EvaluationController controller;

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 3, 4, 5, 7, 8, 9})
    void rejectsEvaluationBeforeCompletionOrAfterCancellationAndRefund(int status) {
        when(orderService.getById(10L)).thenReturn(order(status));

        assertEquals(400, controller.createEvaluation(evaluation(), user()).getCode());
        verifyNoInteractions(evaluationService);
    }

    @Test
    void allowsCompletedUnevaluatedOrder() {
        when(orderService.getById(10L)).thenReturn(order(OrderStatus.COMPLETED));
        Evaluation evaluation = evaluation();
        when(evaluationService.createEvaluation(evaluation)).thenReturn(true);

        assertEquals(200, controller.createEvaluation(evaluation, user()).getCode());
        assertEquals(20L, evaluation.getUserId());
        verify(evaluationService).createEvaluation(evaluation);
    }

    @Test
    void rejectsAlreadyEvaluatedOrder() {
        Order order = order(OrderStatus.COMPLETED);
        order.setIsEvaluated(1);
        when(orderService.getById(10L)).thenReturn(order);

        assertEquals(400, controller.createEvaluation(evaluation(), user()).getCode());
        verifyNoInteractions(evaluationService);
    }

    private Order order(int status) {
        Order order = new Order();
        order.setId(10L);
        order.setUserId(20L);
        order.setServiceId(30L);
        order.setStatus(status);
        order.setIsEvaluated(0);
        return order;
    }

    private Evaluation evaluation() {
        Evaluation evaluation = new Evaluation();
        evaluation.setOrderId(10L);
        evaluation.setServiceId(30L);
        evaluation.setRating(5);
        return evaluation;
    }

    private User user() {
        User user = new User();
        user.setId(20L);
        return user;
    }
}
