public class BidderClient implements AuctionObserver {

    private String name;

    public BidderClient(String name) {
        this.name = name;
    }

    @Override
    public void update(Auction auction, BidTransaction bid) {
        System.out.println(name + " nhận update: giá mới = " + bid.getAmount());
    }
}