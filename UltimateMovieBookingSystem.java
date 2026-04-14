import java.awt.*;
import java.io.*;
import java.util.*;
import javax.swing.*;

// ================= MOVIE CLASS =================
class Movie {
    String name;
    boolean is3D;
    int basePrice;

    Movie(String name, boolean is3D, int basePrice) {
        this.name = name;
        this.is3D = is3D;
        this.basePrice = basePrice;
    }

    public String toString() {
        return name + " (₹" + basePrice + ")";
    }
}

// ================= FILE HANDLER =================
class SeatFileHandler {

    static final String FILE_NAME = "seats.txt";

    public static void saveSeat(String movie, String date, String time, String seat) {
        try {
            FileWriter fw = new FileWriter(FILE_NAME, true);
            fw.write(movie + "|" + date + "|" + time + "|" + seat + "\n");
            fw.close();
        } catch (IOException e) {
            System.out.println("Error saving seat!");
        }
    }

    public static Set<String> loadSeats(String movie, String date, String time) {
        Set<String> seats = new HashSet<>();

        try {
            File file = new File(FILE_NAME);
            if (!file.exists())
                file.createNewFile();

            BufferedReader br = new BufferedReader(new FileReader(file));
            String line;

            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");

                if (parts.length == 4) {
                    if (parts[0].equals(movie) &&
                            parts[1].equals(date) &&
                            parts[2].equals(time)) {

                        seats.add(parts[3]);
                    }
                }
            }
            br.close();

        } catch (IOException e) {
            System.out.println("Error loading seats!");
        }

        return seats;
    }
}

// ================= MAIN SYSTEM =================
public class UltimateMovieBookingSystem extends JFrame {

    CardLayout card = new CardLayout();
    JPanel mainPanel = new JPanel(card);

    Movie[] movies = {
            new Movie("Avengers_Endgame", true, 250),
            new Movie("RRR", true, 180),
            new Movie("Dhurandhar2", false, 220),
            new Movie("Jab We Met", false, 200)
    };

    JComboBox<Movie> movieBox;
    JComboBox<String> theatreBox, timeBox, dateBox;

    String[] theatres = { "PVR", "INOX", "Cinepolis" };
    String[] times = { "10 AM", "2 PM", "6 PM", "9 PM" };
    String[] dates = { "1 May", "2 May", "3 May", "4 May", "5 May" };

    Movie selectedMovie;
    String theatre, time, date;

    JButton[][] seats = new JButton[6][6];
    Set<String> selectedSeats = new HashSet<>();
    Set<String> bookedSeats = new HashSet<>();

    JTextArea ticketArea;

    JLabel availableLabel, bookedLabel, selectedLabel;

    public UltimateMovieBookingSystem() {

        setTitle("🎬 Movie Booking System");
        setSize(900, 700);

        mainPanel.add(page1(), "P1");
        mainPanel.add(page2(), "P2");
        mainPanel.add(page4(), "P4");

        add(mainPanel);
        card.show(mainPanel, "P1");

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    // ================= PAGE 1 =================
    JPanel page1() {
        JPanel p = new JPanel(new GridLayout(4, 1));

        movieBox = new JComboBox<>(movies);

        JButton next = new JButton("Next ➡");

        next.addActionListener(e -> {
            selectedMovie = (Movie) movieBox.getSelectedItem();
            card.show(mainPanel, "P2");
        });

        p.add(new JLabel("🎬 Select Movie", JLabel.CENTER));
        p.add(movieBox);
        p.add(new JLabel("3D Movies: +₹50 per seat", JLabel.CENTER));
        p.add(next);

        return p;
    }

    // ================= PAGE 2 =================
    JPanel page2() {
        JPanel p = new JPanel(new GridLayout(5, 2));

        theatreBox = new JComboBox<>(theatres);
        timeBox = new JComboBox<>(times);
        dateBox = new JComboBox<>(dates);

        JButton prev = new JButton("⬅ Previous");
        JButton next = new JButton("Next ➡");

        prev.addActionListener(e -> card.show(mainPanel, "P1"));

        next.addActionListener(e -> {
            theatre = (String) theatreBox.getSelectedItem();
            time = (String) timeBox.getSelectedItem();
            date = (String) dateBox.getSelectedItem();

            refreshSeatPage();
        });

        p.add(new JLabel("Select Theatre"));
        p.add(theatreBox);

        p.add(new JLabel("Select Showtime"));
        p.add(timeBox);

        p.add(new JLabel("Select Date"));
        p.add(dateBox);

        p.add(prev);
        p.add(next);

        return p;
    }

    // ================= REFRESH SEAT PAGE =================
    void refreshSeatPage() {

        bookedSeats = SeatFileHandler.loadSeats(
                selectedMovie.name, date, time);

        mainPanel.add(page3(), "P3");
        card.show(mainPanel, "P3");
    }

    // ================= PAGE 3 =================
    JPanel page3() {

        JPanel panel = new JPanel(new BorderLayout());

        JLabel screen = new JLabel("🎥 SCREEN THIS SIDE", JLabel.CENTER);
        panel.add(screen, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(7, 7));

        grid.add(new JLabel(""));
        for (int i = 1; i <= 6; i++)
            grid.add(new JLabel("" + i, JLabel.CENTER));

        char row = 'A';
        int availableCount = 0;

        for (int i = 0; i < 6; i++) {
            grid.add(new JLabel("" + row, JLabel.CENTER));

            for (int j = 1; j <= 6; j++) {

                String seat = row + "" + j;
                JButton btn = new JButton(seat);

                if (bookedSeats.contains(seat)) {
                    btn.setBackground(Color.GRAY);
                    btn.setEnabled(false);
                } else {
                    availableCount++;

                    if (i < 2)
                        btn.setBackground(Color.CYAN);
                    else if (i < 4)
                        btn.setBackground(Color.YELLOW);
                    else
                        btn.setBackground(Color.LIGHT_GRAY);
                }

                btn.addActionListener(e -> {
                    toggleSeat(btn, seat);
                    updateSeatStatus();
                });

                seats[i][j - 1] = btn;
                grid.add(btn);
            }
            row++;
        }

        panel.add(grid, BorderLayout.CENTER);

        JPanel statusPanel = new JPanel();
        availableLabel = new JLabel("Available: " + availableCount);
        bookedLabel = new JLabel("Booked: " + bookedSeats.size());
        selectedLabel = new JLabel("Selected: 0");

        statusPanel.add(availableLabel);
        statusPanel.add(bookedLabel);
        statusPanel.add(selectedLabel);

        panel.add(statusPanel, BorderLayout.EAST);

        JPanel bottom = new JPanel();

        JButton prev = new JButton("⬅ Previous");
        JButton book = new JButton("Book ➡");

        prev.addActionListener(e -> card.show(mainPanel, "P2"));
        book.addActionListener(e -> book());

        bottom.add(prev);
        bottom.add(book);

        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    // ================= SEAT =================
    void toggleSeat(JButton btn, String seat) {
        if (selectedSeats.contains(seat)) {
            selectedSeats.remove(seat);
            btn.setBorder(null);
        } else {
            selectedSeats.add(seat);
            btn.setBorder(BorderFactory.createLineBorder(Color.RED, 3));
        }
    }

    void updateSeatStatus() {
        selectedLabel.setText("Selected: " + selectedSeats.size());
    }

    // ================= BOOK =================
    void book() {
        try {
            if (selectedSeats.isEmpty())
                throw new Exception("Select seats!");

            int movieBaseTotal = 0;
            int seatCategoryTotal = 0;
            int extra3DTotal = 0;

            for (String s : selectedSeats) {
                movieBaseTotal += selectedMovie.basePrice;

                char row = s.charAt(0);

                if (row == 'A' || row == 'B')
                    seatCategoryTotal += 100;
                else if (row == 'C' || row == 'D')
                    seatCategoryTotal += 50;

                if (selectedMovie.is3D)
                    extra3DTotal += 50;
            }

            int subtotal = movieBaseTotal + seatCategoryTotal + extra3DTotal;

            double discount = 0;
            if (selectedSeats.size() >= 4)
                discount = subtotal * 0.15;
            else if (selectedSeats.size() >= 2)
                discount = subtotal * 0.10;

            double afterDiscount = subtotal - discount;
            double gst = afterDiscount * 0.18;

            int finalTotal = (int) (afterDiscount + gst);

            for (String s : selectedSeats) {
                bookedSeats.add(s);
                SeatFileHandler.saveSeat(selectedMovie.name, date, time, s);
            }

            showTicket(movieBaseTotal, seatCategoryTotal, extra3DTotal,
                    discount, gst, finalTotal);

            selectedSeats.clear();

            card.show(mainPanel, "P4");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // ================= PAGE 4 =================
    JPanel page4() {
        JPanel p = new JPanel(new BorderLayout());

        ticketArea = new JTextArea();
        ticketArea.setFont(new Font("Monospaced", Font.BOLD, 14));

        JButton exit = new JButton("Exit");
        exit.addActionListener(e -> System.exit(0));

        p.add(new JScrollPane(ticketArea), BorderLayout.CENTER);
        p.add(exit, BorderLayout.SOUTH);

        return p;
    }

    // ================= TICKET =================
    void showTicket(int movieCost, int seatCost, int extra3D,
            double discount, double gst, int total) {

        StringBuilder details = new StringBuilder();

        for (String s : selectedSeats) {
            char row = s.charAt(0);
            int col = s.charAt(1) - '0';

            String pos = (col <= 2) ? "Left" : (col <= 4) ? "Middle" : "Right";

            String cat = (row == 'A' || row == 'B') ? "Diamond" : (row == 'C' || row == 'D') ? "Gold" : "Star";

            details.append(s).append(" [").append(pos)
                    .append(", ").append(cat).append("]\n");
        }

        ticketArea.setText(
                "=========== 🎬 MOVIE TICKET ===========\n" +
                        "Movie     : " + selectedMovie.name + "\n" +
                        "Theatre   : " + theatre + "\n" +
                        "Date      : " + date + "\n" +
                        "Time      : " + time + "\n" +
                        "--------------------------------------\n" +
                        "Seats:\n" + details +
                        "--------------------------------------\n" +
                        "PRICE BREAKDOWN:\n" +
                        "Movie Cost        : ₹" + movieCost + "\n" +
                        "Seat Charges      : ₹" + seatCost + "\n" +
                        "3D Charges        : ₹" + extra3D + "\n" +
                        "--------------------------------------\n" +
                        "Subtotal          : ₹" + (movieCost + seatCost + extra3D) + "\n" +
                        "Discount          : -₹" + (int) discount + "\n" +
                        "GST (18%)         : ₹" + (int) gst + "\n" +
                        "--------------------------------------\n" +
                        "FINAL TOTAL       : ₹" + total + "\n" +
                        "======================================\n" +
                        "🎉 Enjoy Your Movie 🎬");
    }

    public static void main(String[] args) {
        new UltimateMovieBookingSystem();
    }
}