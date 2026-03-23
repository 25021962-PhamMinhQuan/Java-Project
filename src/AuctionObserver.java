public interface AuctionObserver {
    void update(Auction auction, BidTransaction bid);
}