package Bai4;

import java.util.*;

public class CinemaComboDeadlockDemo {
    static class Ticket {

        String ticketId;
        boolean isSold;

        public Ticket(String ticketId) {
            this.ticketId = ticketId;
            this.isSold = false;
        }
    }
    static class TicketPool {

        String roomName;
        List<Ticket> tickets = new ArrayList<>();

        public TicketPool(String roomName, int quantity) {

            this.roomName = roomName;

            for (int i = 1; i <= quantity; i++) {
                String id = roomName + "-" + String.format("%03d", i);
                tickets.add(new Ticket(id));
            }
        }

        public Ticket getAvailableTicket() {

            for (Ticket t : tickets) {
                if (!t.isSold) {
                    t.isSold = true;
                    return t;
                }
            }

            return null;
        }

        public void returnTicket(Ticket t) {
            if (t != null) {
                t.isSold = false;
            }
        }
    }
    static class BookingCounter implements Runnable {

        String name;
        TicketPool roomA;
        TicketPool roomB;
        boolean lockAFirst;

        public BookingCounter(String name, TicketPool roomA, TicketPool roomB, boolean lockAFirst) {
            this.name = name;
            this.roomA = roomA;
            this.roomB = roomB;
            this.lockAFirst = lockAFirst;
        }

        @Override
        public void run() {

            while (true) {

                boolean success;

                if (lockAFirst) {
                    success = sellCombo(roomA, roomB);
                } else {
                    success = sellCombo(roomB, roomA);
                }

                if (!success) {
                    System.out.println(name + ": Bán combo thất bại");
                    break;
                }

                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    break;
                }
            }
        }
        private boolean sellCombo(TicketPool first, TicketPool second) {

            synchronized (first) {

                Ticket t1 = first.getAvailableTicket();

                if (t1 == null) {
                    System.out.println(name + ": Hết vé phòng " + first.roomName);
                    return false;
                }

                System.out.println(name + ": Đã lấy vé " + t1.ticketId);

                try {
                    Thread.sleep(100); // tăng khả năng deadlock
                } catch (InterruptedException e) {}

                synchronized (second) {

                    Ticket t2 = second.getAvailableTicket();

                    if (t2 == null) {

                        first.returnTicket(t1);

                        System.out.println(name + ": Không lấy được vé phòng "
                                + second.roomName + " -> trả lại " + t1.ticketId);

                        return false;
                    }

                    System.out.println(name + " bán COMBO thành công: "
                            + t1.ticketId + " & " + t2.ticketId);

                    return true;
                }
            }
        }
    }
    public static void main(String[] args) {

        TicketPool roomA = new TicketPool("A", 3);
        TicketPool roomB = new TicketPool("B", 3);

        System.out.println("===== DEMO DEADLOCK =====");

        BookingCounter counter1 =
                new BookingCounter("Quầy 1", roomA, roomB, true);

        BookingCounter counter2 =
                new BookingCounter("Quầy 2", roomA, roomB, false);

        Thread t1 = new Thread(counter1);
        Thread t2 = new Thread(counter2);

        t1.start();
        t2.start();
    }
}
