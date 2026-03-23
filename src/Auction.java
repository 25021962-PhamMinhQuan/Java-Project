import java.time.LocalDateTime;
import java.util.*;

public class Auction {
    // tạo một mảng Status đặc biệt các giai đoạn của quá trình đấu giá
    public enum Status {OPEN, RUNNING, FINISHED, CANCELED}

    private Item item;

    // cnay để cập nhận trạng thái của giao dịch
    private Status status;

    // cái list này để lưu lịch sử giao dịch
    private List<BidTransaction> bids;

    private Bidder highestBidder;

    private List<AuctionObserver> observers = new ArrayList<>();

    // tạo ra một hàng đợi ưu tiên cho những người sử dụng lệnh đặt tự động
    private PriorityQueue<AutoBid> autoBids;

    public Auction(Item item) {
        this.item = item;
        this.status = Status.OPEN;
        this.bids = new ArrayList<>();

        // khởi tạo ra mảng với yêu cầu (logic) là sắp xếp theo thứ tự nhỏ dần của giá trần và chx nạp object j đâu
        autoBids = new PriorityQueue<>(
                (a, b) -> {
                    int logic = Double.compare(b.getMaxBid(), a.getMaxBid());
                    if(logic == 0){
                        return a.getTime().compareTo(b.getTime());
                    }
                    return logic;
                }
        );
    }

    // nếu giao dịch đang mở thì đổi trạng thái nó thành hoạt động
    public void start() {
        if (status == Status.OPEN) {
            status = Status.RUNNING;
        }
    }

    // thêm người theo dõi vào list observers (list mẹ của cái bidder client để thông báo giao dịch ý)
    public void addObserver(AuctionObserver observer) {
        observers.add(observer);
    }


    private void notifyObservers(BidTransaction bid) {
        for (AuctionObserver o : observers) {
            // đoạn này this có nghĩa là nạp cái auction này vào bâyh thì chx hẳn là có tdung nhma khi thiết kế giao diện thì cnay sẽ cung cấp các thông tin như đang đấu giá sản phẩm nào bla bla
            o.update(this, bid);
        }
    }

    // nếu có ng dùng auto bid thì thêm họ vào danh sách hàng chờ ưu tiên
    public void addAutoBid(AutoBid autoBid) {
        autoBids.add(autoBid);
    }

    // synchronized là để đảm bảo chỉ có 1 người đặt giá 1 lúc ko xảy ra trg hợp 1 lucs 2 ng đặt
    public synchronized void placeBid(Bidder bidder, double amount) {

        // đoạn này là nếu có 1 người tăng giá thủ công thì set cái tigger auto = true để có thể chạy autobid
        placeBidInternal(bidder, amount, true);
    }

    private void placeBidInternal(Bidder bidder, double amount, boolean triggerAuto) {

        if (status != Status.RUNNING) {
            throw new IllegalStateException("Auction not running");
        }

        if (LocalDateTime.now().isAfter(item.getEndTime())) {
            finish();
            throw new IllegalStateException("Auction ended");
        }

        if (amount <= item.getCurrentPrice()) {
            throw new IllegalArgumentException("Bid too low");
        }

        item.setCurrentPrice(amount);
        highestBidder = bidder;

        BidTransaction bid = new BidTransaction(bidder, amount);
        // thêm giao dịch vào lịch sử
        bids.add(bid);

        // anti-sniping
        if (item.getEndTime().minusSeconds(30).isBefore(LocalDateTime.now())) {
            item.extendTime(60);
        }

        notifyObservers(bid);

        // đây chính là phần để chạy autobid
        if (triggerAuto) {
            processAutoBids();
        }
    }

    private void processAutoBids() {

        if (autoBids.isEmpty()) return;

        AutoBid first = autoBids.poll();

        if (first.getMaxBid() <= item.getCurrentPrice()) {
            autoBids.add(first);
            return;
        }

        if (autoBids.isEmpty()) {
            double next = Math.min(
                    first.getMaxBid(),
                    item.getCurrentPrice() + first.getIncrement()
            );

            // cái trigger trả và false nếu ko thì nó sẽ chạy vô hạn
            placeBidInternal(first.getBidder(), next, false);

            autoBids.add(first);
            return;
        }

        AutoBid second = autoBids.peek();
        // đgian là có 2 thằng chs auto với nhau thì thằng thắng 100% là thg có trần lớn hơn
        // nên là cứ lấy max của thg bé hơn giá công vs sự tăng hoặc max của thg lớn hơn thôi
        double next = Math.min(
                first.getMaxBid(),
                second.getMaxBid() + first.getIncrement()
        );

        placeBidInternal(first.getBidder(), next, false);

        autoBids.add(first);
    }

    public void finish() {
        if (status == Status.RUNNING) {
            status = Status.FINISHED;
        }
    }

    public Bidder getWinner() {
        if (status == Status.FINISHED) {
            return highestBidder;
        } else {
            return null;
        }
    }

    public double getCurrentPrice() {
        return item.getCurrentPrice();
    }

    public Status getStatus() {
        return status;
    }

    public List<BidTransaction> getBids() {
        return bids;
    }
}