package Bai2;

import java.util.*;

public class TicketPool {

    private String roomName;
    private List<Ticket> tickets;
    private int nextId;

    public TicketPool(String roomName, int quantity) {
        this.roomName = roomName;
        this.tickets = new ArrayList<>();

        for (int i = 1; i <= quantity; i++) {
            String id = roomName + "-" + String.format("%03d", i);
            tickets.add(new Ticket(id, roomName));
        }

        nextId = quantity + 1;
    }

    public synchronized Ticket sellTicket() {

        for (Ticket t : tickets) {
            if (!t.isSold()) {
                t.setSold(true);
                return t;
            }
        }

        return null;
    }

    public synchronized void addTickets(int count) {

        for (int i = 0; i < count; i++) {

            String id = roomName + "-" + String.format("%03d", nextId++);
            tickets.add(new Ticket(id, roomName));

        }

        System.out.println("Nhà cung cấp: Đã thêm " + count + " vé vào phòng " + roomName);
    }

    public int remainingTickets() {

        int count = 0;

        for (Ticket t : tickets) {
            if (!t.isSold()) count++;
        }

        return count;
    }
}
