package Bai2;

import java.util.Random;

public class BookingCounter implements Runnable {

    private String counterName;
    private TicketPool roomA;
    private TicketPool roomB;
    private int soldCount = 0;

    private Random random = new Random();

    public BookingCounter(String counterName, TicketPool roomA, TicketPool roomB) {
        this.counterName = counterName;
        this.roomA = roomA;
        this.roomB = roomB;
    }

    public int getSoldCount() {
        return soldCount;
    }

    @Override
    public void run() {

        while (true) {

            Ticket ticket;

            if (random.nextBoolean()) {
                System.out.println(counterName + " bán vé phòng A");
                ticket = roomA.sellTicket();
            } else {
                System.out.println(counterName + " bán vé phòng B");
                ticket = roomB.sellTicket();
            }

            if (ticket != null) {

                soldCount++;
                System.out.println(counterName + " đã bán vé " + ticket.getTicketId());

            }

            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                break;
            }
        }
    }
}
