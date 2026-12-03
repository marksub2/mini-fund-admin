import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;
import java.math.RoundingMode;

class Trade {
    private String name;
    private int number;
    private BigDecimal price;

    public Trade(String name, int number, BigDecimal price) {
        if (number <= 0){
            throw new IllegalArgumentException("수량은 0보다 커야 합니다: " + number);
        }
        this.name = name;
        this.number = number;
        this.price = price;
    }

    public BigDecimal getAmount() {
        BigDecimal qty = BigDecimal.valueOf(number);
        return qty.multiply(price);
    }
}
class Fund {
    private String name;
    private List<Trade> trades;

    
    public Fund(String name){
        this.name = name;
        this.trades = new ArrayList<>();

    }


    public void addTrade(Trade trade){
        //거래를 추가하는 기능
        trades.add(trade);

    }
    public BigDecimal getTotalAmount(){
        //모든 거래 금액의 합을 돌려주는 기능
        BigDecimal total = BigDecimal.ZERO;
        for (Trade trade : trades ) {
            total = total.add(trade.getAmount());
        }
        return total;
    }

}

interface FeePolicy {
    BigDecimal calculate(BigDecimal amount);
}

class RateFeePolicy implements FeePolicy {
    public BigDecimal calculate(BigDecimal price){
        return price.multiply(new BigDecimal("0.01"));
    }
}

class FixedFeePolicy implements FeePolicy {
    public BigDecimal calculate(BigDecimal price) {
        return BigDecimal.valueOf(10);
    }
}
class NavMath {
    static final BigDecimal THOUSAND = new BigDecimal("1000");
    static BigDecimal calculatePrice(BigDecimal netAsset, BigDecimal totalUnits){//순자산 * 1,000 / 총좌수
        return netAsset.multiply(THOUSAND).divide(totalUnits, 2, RoundingMode.HALF_UP);
    }

    static BigDecimal amountToUnits(BigDecimal amount, BigDecimal price){//금액 * 1,000 / 기준가
        return amount.multiply(THOUSAND).divide(price, 0, RoundingMode.DOWN);
    }

    static BigDecimal unitsToAmount(BigDecimal units, BigDecimal price){//좌수 * 기준가 / 1,000
        return units.multiply(price).divide(THOUSAND, 0, RoundingMode.DOWN);
    }
}

public class Main {
    public static void main(String[] args) {



        Fund fund = new Fund("첫번째 펀드");
        fund.addTrade(new Trade("삼성전자", 3, new BigDecimal("0.1")));
        try{
            fund.addTrade(new Trade("현대자동차", 0, new BigDecimal("5")));
        } catch (IllegalArgumentException e){
            System.out.println(e.getMessage());
        }

        fund.addTrade(new Trade("LG전자", 5, new BigDecimal("0.5")));
        fund.addTrade(new Trade("SK하이닉스", 10, new BigDecimal("5.5")));

        BigDecimal total = fund.getTotalAmount();
        System.out.println(total);
        FeePolicy policy = new RateFeePolicy();
        System.out.println(policy.calculate(total));
        policy = new FixedFeePolicy();
        System.out.println(policy.calculate(total));
        System.out.println(NavMath.calculatePrice(new BigDecimal("7373000000"), new BigDecimal("7300000000")));
        System.out.println(NavMath.calculatePrice(new BigDecimal("8050000000"), new BigDecimal("8030000000")));
        System.out.println(NavMath.calculatePrice(new BigDecimal("998495"),new BigDecimal("1000000")));
        System.out.println(NavMath.calculatePrice(new BigDecimal("998494"),new BigDecimal("1000000")));
        System.out.println(NavMath.amountToUnits(new BigDecimal("737300000"), new BigDecimal("1010.00")));
        System.out.println(NavMath.unitsToAmount(new BigDecimal("2190000000"), new BigDecimal("1002.49")));
    }
}