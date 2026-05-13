package com.bt.bt3ss14;

//Start Transaction
//     |
//Lock Product (PESSIMISTIC_WRITE)
//     |
//Check stock >= quantity?
//        /       \
//Yes         No
// |           |
//Create Order  Return "Hết hàng"
//Update Stock
//Commit Transaction
//Catch Exception -> Return "Hệ thống đang bận"
//End Transaction
public class FlashSaleService {

    public String buyProduct(Long productId, Long userId, int quantity) {
        Session session = HibernateUtils.getSessionFactory().openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();

            Product product = session.get(Product.class, productId, LockMode.PESSIMISTIC_WRITE);
            if (product == null) {
                throw new Exception("Sản phẩm không tồn tại!");
            }

            if (product.getStock() < quantity) {
                return "Sản phẩm đã hết hàng!";
            }


            Order order = new Order();
            order.setUserId(userId);
            order.setProductId(productId);
            order.setQuantity(quantity);
            order.setStatus("CONFIRMED");
            session.save(order);


            product.setStock(product.getStock() - quantity);
            session.update(product);

            tx.commit();
            return "Mua sản phẩm thành công!";

        } catch (PessimisticLockException | OptimisticLockException e) {
            if (tx != null) tx.rollback();
            return "Hệ thống đang bận, vui lòng thử lại sau!";
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            return "Lỗi: " + e.getMessage();
        } finally {
            session.close();
        }
    }
}