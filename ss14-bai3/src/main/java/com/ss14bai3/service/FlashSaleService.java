package com.ss14bai3.service;

import com.ss14bai3.config.HibernateUtils;
import com.ss14bai3.entity.dto.Product;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.springframework.core.annotation.Order;

public class FlashSaleService {

    public String buyNow(Long productId, Long userId) {

        Transaction tx = null;

        try (Session session = HibernateUtils.getSessionFactory().openSession()) {

            tx = session.beginTransaction();

            Product product = session.find(Product.class, productId);

            if (product == null) {
                throw new RuntimeException("Sản phẩm không tồn tại");
            }

            if (product.getStock() <= 0) {
                throw new RuntimeException("Hết hàng");
            }

            // 3. Trừ kho
            product.setStock(product.getStock() - 1);
            session.merge(product);

            Order order = new Order();
            order.setUserId(userId);
            order.setProductId(productId);
            order.setQuantity(1);
            order.setStatus("CONFIRMED");

            session.save(order);

            tx.commit();

            return "Mua thành công";

        } catch (org.hibernate.StaleObjectStateException
                 | jakarta.persistence.OptimisticLockException e) {

            if (tx != null) tx.rollback();

            return "Hệ thống đang bận, vui lòng thử lại sau";

        } catch (Exception e) {

            if (tx != null) tx.rollback();

            return e.getMessage();

        }
    }
}