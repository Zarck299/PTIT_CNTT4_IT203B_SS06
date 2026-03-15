package Bai6;

import java.util.*;
import java.util.concurrent.*;
import java.lang.management.*;

public class CinemaSimulationSystem {
    static class Ticket {
        String id;
        boolean sold = false;
        public Ticket(String id) {
            this.id = id;
        }
    }
    static class Room {
        String name;
        List<Ticket> tickets = new ArrayList<>();

        public Room(String name, int capacity) {
            this.name = name;

            for (int i = 1; i <= capacity; i++) {
                tickets.add(new Ticket(name + "-" + String.format("%03d", i)));
            }
        }
        public synchronized Ticket sellTicket() {

            for (Ticket t : tickets) {

                if (!t.sold) {
                    t.sold = true;
                    return t;
                }

            }
            return null;
        }
        public int soldCount() {

            int count = 0;

            for (Ticket t : tickets) {
                if (t.sold) count++;
            }

            return count;
        }

        public int capacity() {
            return tickets.size();
        }
    }
    static class BookingCounter implements Runnable {

        String name;
        List<Room> rooms;
        volatile boolean running = true;

        public BookingCounter(String name, List<Room> rooms) {
            this.name = name;
            this.rooms = rooms;
        }

        @Override
        public void run() {

            Random rand = new Random();

            System.out.println(name + " bắt đầu bán vé...");

            while (running) {

                Room room = rooms.get(rand.nextInt(rooms.size()));

                Ticket t = room.sellTicket();

                if (t != null) {

                    System.out.println(name + " bán vé " + t.id);

                }

                try {

                    Thread.sleep(500);

                } catch (InterruptedException e) {
                    return;
                }
            }
        }

        public void stop() {
            running = false;
        }
    }
    static class DeadlockDetector implements Runnable {
        @Override
        public void run() {
            ThreadMXBean bean = ManagementFactory.getThreadMXBean();
            long[] ids = bean.findDeadlockedThreads();
            if (ids != null) {
                System.out.println("Phát hiện DEADLOCK!");

                ThreadInfo[] infos = bean.getThreadInfo(ids);

                for (ThreadInfo info : infos) {

                    System.out.println(info.getThreadName()
                            + " đang bị deadlock.");
                }
            } else {
                System.out.println("Không phát hiện deadlock.");
            }
        }
    }
    static void printStats(List<Room> rooms) {
        System.out.println("\n=== THỐNG KÊ HIỆN TẠI ===");
        int totalSold = 0;
        for (Room r : rooms) {
            int sold = r.soldCount();
            System.out.println("Phòng " + r.name +
                    ": Đã bán " + sold +
                    "/" + r.capacity() + " vé");
            totalSold += sold;
        }
        int revenue = totalSold * 250000;
        System.out.println("Tổng doanh thu: " + revenue + " VNĐ\n");
    }
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ExecutorService executor = null;
        List<Room> rooms = new ArrayList<>();
        List<BookingCounter> counters = new ArrayList<>();
        boolean simulationRunning = false;
        while (true) {
            System.out.println("\n===== MENU =====");
            System.out.println("1. Bắt đầu mô phỏng");
            System.out.println("2. Tạm dừng mô phỏng");
            System.out.println("3. Tiếp tục mô phỏng");
            System.out.println("4. Thêm vé vào phòng");
            System.out.println("5. Xem thống kê");
            System.out.println("6. Phát hiện deadlock");
            System.out.println("7. Thoát");
            int choice = sc.nextInt();
            switch (choice) {
                case 1:
                    System.out.print("Nhập số phòng: ");
                    int roomCount = sc.nextInt();
                    System.out.print("Nhập số vé/phòng: ");
                    int ticketCount = sc.nextInt();
                    System.out.print("Nhập số quầy: ");
                    int counterCount = sc.nextInt();
                    rooms.clear();
                    counters.clear();
                    for (int i = 0; i < roomCount; i++) {
                        char name = (char) ('A' + i);
                        rooms.add(new Room(String.valueOf(name), ticketCount));
                    }
                    executor = Executors.newFixedThreadPool(counterCount);
                    for (int i = 1; i <= counterCount; i++) {
                        BookingCounter counter =
                                new BookingCounter("Quầy " + i, rooms);
                        counters.add(counter);
                        executor.submit(counter);
                    }
                    simulationRunning = true;
                    System.out.println("Đã khởi tạo hệ thống với "
                            + roomCount + " phòng, "
                            + (roomCount * ticketCount) + " vé, "
                            + counterCount + " quầy");
                    break;
                case 2:
                    if (simulationRunning) {
                        for (BookingCounter c : counters) {
                            c.stop();
                        }
                        System.out.println("Đã tạm dừng tất cả quầy.");
                    }
                    break;

                case 3:

                    if (!simulationRunning) {

                        executor = Executors.newFixedThreadPool(counters.size());

                        for (BookingCounter c : counters) {

                            executor.submit(c);

                        }

                        simulationRunning = true;

                        System.out.println("Đã tiếp tục mô phỏng.");
                    }

                    break;

                case 4:

                    System.out.print("Chọn phòng (A,B,C...): ");

                    String roomName = sc.next();

                    for (Room r : rooms) {

                        if (r.name.equalsIgnoreCase(roomName)) {

                            r.tickets.add(new Ticket(
                                    roomName + "-"
                                            + String.format("%03d", r.capacity() + 1)));

                            System.out.println("Đã thêm vé vào phòng " + roomName);

                        }
                    }

                    break;

                case 5:

                    printStats(rooms);

                    break;

                case 6:

                    System.out.println("Đang quét deadlock...");

                    new DeadlockDetector().run();

                    break;

                case 7:

                    System.out.println("Đang dừng hệ thống...");

                    if (executor != null) executor.shutdownNow();

                    System.out.println("Kết thúc chương trình.");

                    return;
            }
        }
    }
}

