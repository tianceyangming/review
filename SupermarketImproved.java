import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

// 促销策略接口
interface PromotionStrategy {
    BigDecimal apply(BigDecimal originalTotal, Map<Fruit, Integer> items);
}

// 无促销策略
class NoDiscountStrategy implements PromotionStrategy {
    @Override
    public BigDecimal apply(BigDecimal originalTotal, Map<Fruit, Integer> items) {
        return originalTotal;
    }
}

// 草莓8折策略
class StrawberryDiscountStrategy implements PromotionStrategy {
    private static final BigDecimal DISCOUNT = new BigDecimal("0.8");

    @Override
    public BigDecimal apply(BigDecimal originalTotal, Map<Fruit, Integer> items) {
        BigDecimal strawberryTotal = BigDecimal.ZERO;
        for (Map.Entry<Fruit, Integer> entry : items.entrySet()) {
            if ("草莓".equals(entry.getKey().getName())) {
                strawberryTotal = entry.getKey().getPricePerJin()
                        .multiply(new BigDecimal(entry.getValue()));
            }
        }
        // 草莓部分打8折，其他部分不变
        return originalTotal.subtract(strawberryTotal.multiply(new BigDecimal("0.2")));
    }
}

// 满100减10策略（可组合其他折扣）
class FullReductionStrategy implements PromotionStrategy {
    private final PromotionStrategy baseStrategy;

    public FullReductionStrategy(PromotionStrategy baseStrategy) {
        this.baseStrategy = baseStrategy;
    }

    @Override
    public BigDecimal apply(BigDecimal originalTotal, Map<Fruit, Integer> items) {
        BigDecimal discountedTotal = baseStrategy.apply(originalTotal, items);
        // 满100减10，每满100减10
        BigDecimal reduction = discountedTotal.divide(new BigDecimal("100"), 0, RoundingMode.DOWN)
                .multiply(new BigDecimal("10"));
        return discountedTotal.subtract(reduction);
    }
}

// 水果类
class Fruit {
    private final String name;
    private final BigDecimal pricePerJin;

    public Fruit(String name, double pricePerJin) {
        this.name = name;
        this.pricePerJin = new BigDecimal(String.valueOf(pricePerJin));
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPricePerJin() {
        return pricePerJin;
    }
}

// 购物车类
class ShoppingCart {
    private final Map<Fruit, Integer> items = new HashMap<>();
    private PromotionStrategy promotionStrategy = new NoDiscountStrategy();

    public void add(Fruit fruit, int jin) {
        if (jin < 0) {
            throw new IllegalArgumentException("斤数不能为负数");
        }
        items.put(fruit, jin);
    }

    public void setPromotionStrategy(PromotionStrategy strategy) {
        this.promotionStrategy = strategy;
    }

    public BigDecimal calculateTotal() {
        BigDecimal originalTotal = BigDecimal.ZERO;
        for (Map.Entry<Fruit, Integer> entry : items.entrySet()) {
            originalTotal = originalTotal.add(
                    entry.getKey().getPricePerJin().multiply(new BigDecimal(entry.getValue()))
            );
        }
        return promotionStrategy.apply(originalTotal, items);
    }
}

// 主程序
public class SupermarketImproved {
    // 预定义水果
    private static final Fruit APPLE = new Fruit("苹果", 8);
    private static final Fruit STRAWBERRY = new Fruit("草莓", 13);
    private static final Fruit MANGO = new Fruit("芒果", 20);

    // 顾客A：苹果+草莓，无促销
    public static BigDecimal customerA(int appleJin, int strawberryJin) {
        ShoppingCart cart = new ShoppingCart();
        cart.add(APPLE, appleJin);
        cart.add(STRAWBERRY, strawberryJin);
        return cart.calculateTotal();
    }

    // 顾客B：苹果+草莓+芒果，无促销
    public static BigDecimal customerB(int appleJin, int strawberryJin, int mangoJin) {
        ShoppingCart cart = new ShoppingCart();
        cart.add(APPLE, appleJin);
        cart.add(STRAWBERRY, strawberryJin);
        cart.add(MANGO, mangoJin);
        return cart.calculateTotal();
    }

    // 顾客C：苹果+草莓+芒果，草莓8折
    public static BigDecimal customerC(int appleJin, int strawberryJin, int mangoJin) {
        ShoppingCart cart = new ShoppingCart();
        cart.add(APPLE, appleJin);
        cart.add(STRAWBERRY, strawberryJin);
        cart.add(MANGO, mangoJin);
        cart.setPromotionStrategy(new StrawberryDiscountStrategy());
        return cart.calculateTotal();
    }

    // 顾客D：苹果+草莓+芒果，草莓8折+满100减10
    public static BigDecimal customerD(int appleJin, int strawberryJin, int mangoJin) {
        ShoppingCart cart = new ShoppingCart();
        cart.add(APPLE, appleJin);
        cart.add(STRAWBERRY, strawberryJin);
        cart.add(MANGO, mangoJin);
        cart.setPromotionStrategy(new FullReductionStrategy(new StrawberryDiscountStrategy()));
        return cart.calculateTotal();
    }

    public static void main(String[] args) {
        // 测试用例1：小额购买
        System.out.println("顾客A (2斤苹果, 3斤草莓)：" + customerA(2, 3));          // 8*2 + 13*3 = 55
        System.out.println("顾客B (2斤苹果, 3斤草莓, 1斤芒果)：" + customerB(2, 3, 1)); // 55 + 20 = 75
        System.out.println("顾客C (2斤苹果, 3斤草莓, 1斤芒果)：" + customerC(2, 3, 1)); // 16 + (13*0.8*3) + 20 = 67.2
        System.out.println("顾客D (2斤苹果, 3斤草莓, 1斤芒果)：" + customerD(2, 3, 1)); // 67.2 < 100 → 67.2

        // 测试用例2：触发满减
        System.out.println("\n--- 满减测试 ---");
        System.out.println("顾客D (10斤苹果, 10斤草莓, 10斤芒果)：" + customerD(10, 10, 10));
        // 计算：8*10 + (13*0.8*10) + 20*10 = 80 + 104 + 200 = 384 → 满减30 → 354
    }
}