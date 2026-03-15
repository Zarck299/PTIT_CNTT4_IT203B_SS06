package Bai5;

import java.util.*;

public class OnlineCinemaSystem {
    static class Ticket {
        String ticketId;
        boolean isSold = false;
        boolean isHeld = false;
        boolean isVIP;
        long holdExpiryTime = 0;
        String heldBy = null;

        public Ticket(String ticketId) {
            this.ticketId = ticketId;
        }
    }
    static class TicketPool {

        String roomName;
        List<Ticket> tickets = new ArrayList<>();

        public TicketPool(String roomName, int capacity) {

            this.roomName = roomName;

            for (int i = 1; i <= capacity; i++) {
                String id = roomName + "-" + String.format("%03d", i);
                tickets.add(new Ticket(id));
            }
        }

        // giữ vé
        public synchronized Ticket holdTicket(String counterName, boolean vip) {

            for (Ticket t : tickets) {

                if (!t.isSold && !t.isHeld) {

                    t.isHeld = true;
                    t.isVIP = vip;
                    t.heldBy = counterName;

                    t.holdExpiryTime = System.currentTimeMillis() + 5000;

                    System.out.println(counterName +
                            ": Đã giữ vé " + t.ticketId +
                            (vip ? " (VIP)" : "") +
                            ". Vui lòng thanh toán trong 5s");

                    return t;
                }
            }

            System.out.println(counterName +
                    ": Không còn vé trống phòng " + roomName);

            return null;
        }

        // thanh toán vé đã giữ
        public synchronized void sellHeldTicket(Ticket t, String counterName) {

            if (t == null) return;

            if (t.isHeld && !t.isSold && counterName.equals(t.heldBy)) {

                t.isSold = true;
                t.isHeld = false;

                System.out.println(counterName +
                        ": Thanh toán thành công vé " + t.ticketId);
            }
        }

        // trả lại vé hết hạn
        public synchronized void releaseExpiredTickets() {

            long now = System.currentTimeMillis();

            for (Ticket t : tickets) {

                if (t.isHeld && !t.isSold && now > t.holdExpiryTime) {

                    System.out.println("TimeoutManager: Vé "
                            + t.ticketId +
                            " hết hạn giữ, đã trả lại kho");

                    t.isHeld = false;
                    t.heldBy = null;
                }
            }
        }
    }
    static class BookingCounter implements Runnable {

        String name;

        TicketPool roomA;
        TicketPool roomB;
        TicketPool roomC;

        Random random = new Random();

        public BookingCounter(String name,
                              TicketPool roomA,
                              TicketPool roomB,
                              TicketPool roomC) {

            this.name = name;
            this.roomA = roomA;
            this.roomB = roomB;
            this.roomC = roomC;
        }

        @Override
        public void run() {

            while (true) {

                TicketPool pool = pickRandomRoom();

                boolean vip = random.nextInt(5) == 0;

                Ticket t = pool.holdTicket(name, vip);

                if (t != null) {

                    try {

                        Thread.sleep(3000);

                    } catch (InterruptedException e) {
                        return;
                    }

                    if (random.nextBoolean()) {

                        pool.sellHeldTicket(t, name);

                    } else {

                        System.out.println(name +
                                ": Khách không thanh toán vé "
                                + t.ticketId);
                    }
                }

                try {

                    Thread.sleep(1000);

                } catch (InterruptedException e) {
                    return;
                }
            }
        }

        private TicketPool pickRandomRoom() {

            int r = random.nextInt(3);

            if (r == 0) return roomA;
            if (r == 1) return roomB;
            return roomC;
        }
    }
    static class TimeoutManager implements Runnable {

        List<TicketPool> pools;

        public TimeoutManager(List<TicketPool> pools) {
            this.pools = pools;
        }

        @Override
        public void run() {

            while (true) {

                for (TicketPool p : pools) {
                    p.releaseExpiredTickets();
                }

                try {

                    Thread.sleep(1000);

                } catch (InterruptedException e) {
                    return;
                }
            }
        }
    }
    public static void main(String[] args) {

        TicketPool roomA = new TicketPool("A", 5);
        TicketPool roomB = new TicketPool("B", 4);
        TicketPool roomC = new TicketPool("C", 6);

        List<TicketPool> pools = Arrays.asList(roomA, roomB, roomC);

        Thread timeoutThread =
                new Thread(new TimeoutManager(pools));

        timeoutThread.start();

        for (int i = 1; i <= 5; i++) {

            Thread t = new Thread(
                    new BookingCounter(
                            "Quầy " + i,
                            roomA,
                            roomB,
                            roomC
                    )
            );

            t.start();
        }
    }
}