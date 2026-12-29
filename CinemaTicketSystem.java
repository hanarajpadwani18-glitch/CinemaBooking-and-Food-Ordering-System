import javax.swing.*; import javax.swing.border.*;
import java.awt.*; import java.io.*;
import java.util.*; public class CinemaTicketSystem extends JFrame {
static final String SAVE_FILE = "cinema-viva.ser"; static final Color BG = new Color(13, 18, 33);
static final Color PANEL = new Color(24, 32, 53); static final Color PANEL2 = new Color(31, 41, 66);
static final Color NAVY = new Color(16, 24, 43); static final Color PURPLE = new Color(125, 93, 255);
static final Color TEAL = new Color(37, 201, 164); static final Color ROSE = new Color(242, 101, 126);
static final Color GOLD = new Color(255, 194, 92); static final Color WHITE = new Color(239, 243, 252);
static final Color MUTED = new Color(165, 176, 199); Store data = load();
JComboBox<Show> showBox = new JComboBox<>(); JComboBox<Food> foodBox = new JComboBox<>();
JTextField name = new JTextField(12), bookingId = new JTextField(10), foodBookingId = new JTextField(10); JSpinner quantity = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
JTextArea details = new JTextArea(), foodDetails = new JTextArea(); JButton[][] seatButtons = new JButton[5][8];
LinkedHashSet<String> selected = new LinkedHashSet<>(); ArrayList<Cart> cart = new ArrayList<>();
JTabbedPane tabs = new JTabbedPane(); CinemaTicketSystem() {
super("CinemaDesk | Ticket Booking & Food Ordering"); setSize(1120, 760);
setMinimumSize(new Dimension(900, 650)); setLocationRelativeTo(null);
setDefaultCloseOperation(EXIT_ON_CLOSE); getContentPane().setBackground(BG);
getContentPane().setLayout(new BorderLayout()); styleGlobalComponents();
JPanel header = new JPanel(new BorderLayout()); header.setBackground(NAVY);
header.setBorder(new EmptyBorder(18, 25, 18, 25)); JPanel brand = new JPanel(new GridLayout(2, 1, 0, 3));
brand.setOpaque(false); JLabel title = new JLabel("CINEMA DESK");
title.setForeground(WHITE); title.setFont(new Font("SansSerif", Font.BOLD, 25));
JLabel subtitle = new JLabel("MOVIE TICKETS  •  FOOD ORDERS  •  EASY BOOKING"); subtitle.setForeground(MUTED);
subtitle.setFont(new Font("SansSerif", Font.PLAIN, 11)); brand.add(title);
brand.add(subtitle); JLabel status = new JLabel("●  SYSTEM ONLINE  ");
status.setForeground(TEAL); status.setFont(new Font("SansSerif", Font.BOLD, 12));
header.add(brand, BorderLayout.WEST); header.add(status, BorderLayout.EAST);
add(header, BorderLayout.NORTH); tabs.setFont(new Font("SansSerif", Font.BOLD, 14));
tabs.setBackground(PANEL); tabs.setForeground(WHITE);
tabs.setOpaque(true); tabs.addTab("   TICKETS   ", ticketsTab());
tabs.addTab("   FOOD ORDERS   ", foodTab()); tabs.addTab("   RECORDS   ", recordsTab());
tabs.addTab("   ADMIN   ", adminTab()); add(tabs, BorderLayout.CENTER);
for (JTextArea a : new JTextArea[]{ details, foodDetails}
) { a.setEditable(false);
a.setFont(new Font("Monospaced", Font.PLAIN, 14)); a.setBackground(PANEL);
a.setForeground(WHITE); a.setCaretColor(WHITE);
a.setMargin(new Insets(18, 20, 18, 20)); }
for (JTextField t : new JTextField[]{ name, bookingId, foodBookingId}
) { t.setFont(new Font("SansSerif", Font.PLAIN, 14));
t.setBackground(PANEL2); t.setForeground(WHITE);
t.setCaretColor(WHITE); t.setBorder(new CompoundBorder( new LineBorder(new Color(64, 77, 109), 1, true), new EmptyBorder(8, 10, 8, 10)));
} showBox.addActionListener(e -> {
selected.clear(); updateSeats(); } );
refresh(); }
void styleGlobalComponents() { UIManager.put("ToolTip.background", PANEL2);
UIManager.put("ToolTip.foreground", WHITE); UIManager.put("OptionPane.background", PANEL);
UIManager.put("Panel.background", BG); UIManager.put("ComboBox.background", PANEL2);
UIManager.put("ComboBox.foreground", WHITE); UIManager.put("TabbedPane.background", PANEL);
UIManager.put("TabbedPane.foreground", WHITE); UIManager.put("TabbedPane.selected", PURPLE);
UIManager.put("Spinner.background", PANEL2); UIManager.put("Spinner.foreground", WHITE);
} JPanel page() {
JPanel p = new JPanel(new BorderLayout(14, 14)); p.setBackground(BG);
p.setBorder(new EmptyBorder(20, 22, 20, 22)); return p;
} JPanel bar() {
JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10)); p.setBackground(PANEL);
p.setBorder(new EmptyBorder(8, 10, 8, 10)); return p;
} JLabel label(String value) {
JLabel l = new JLabel(value); l.setForeground(MUTED);
l.setFont(new Font("SansSerif", Font.BOLD, 13)); return l;
} JButton button(String text, Runnable action) {
JButton b = new JButton(text); b.setFont(new Font("SansSerif", Font.BOLD, 13));
b.setForeground(Color.WHITE); b.setBackground(PURPLE);
b.setOpaque(true); b.setFocusPainted(false);
b.setBorder(new EmptyBorder(11, 17, 11, 17)); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
b.addActionListener(e -> { try {
action.run(); } catch (Exception ex) {
JOptionPane.showMessageDialog(this, ex.getMessage(), "CinemaDesk", JOptionPane.WARNING_MESSAGE); } }
); return b;
} JPanel section(String heading, String description) {
JPanel p = new JPanel(new BorderLayout(0, 5)); p.setBackground(BG);
JLabel h = new JLabel(heading); h.setForeground(WHITE);
h.setFont(new Font("SansSerif", Font.BOLD, 21)); JLabel d = new JLabel(description);
d.setForeground(MUTED); d.setFont(new Font("SansSerif", Font.PLAIN, 12));
p.add(h, BorderLayout.NORTH); p.add(d, BorderLayout.SOUTH);
return p; }
static String code(int row, int col) { return "" + (char) ('A' + row) + (col + 1);
} static int row(String s) {
return s.charAt(0) - 'A'; }
static int col(String s) { return Integer.parseInt(s.substring(1)) - 1;
} void changed() {
save(); refresh();
} JPanel ticketsTab() {
JPanel p = page(); JPanel top = new JPanel(new BorderLayout(12, 12));
top.setBackground(BG); top.add(section("Book your movie", "Choose a show, enter customer details and select your seats."), BorderLayout.NORTH);
JPanel fields = bar(); fields.add(label("MOVIE / SHOWTIME"));
showBox.setPreferredSize(new Dimension(260, 36)); fields.add(showBox);
fields.add(label("CUSTOMER NAME")); name.setPreferredSize(new Dimension(190, 36));
fields.add(name); top.add(fields, BorderLayout.SOUTH);
p.add(top, BorderLayout.NORTH); JPanel cinema = new JPanel(new BorderLayout(12, 15));
cinema.setBackground(PANEL); cinema.setBorder(new CompoundBorder(new LineBorder(new Color(54, 67, 98), 1, true), new EmptyBorder(18, 22, 18, 22)));
JLabel screen = new JLabel("S C R E E N", SwingConstants.CENTER); screen.setOpaque(true);
screen.setBackground(new Color(65, 77, 111)); screen.setForeground(WHITE);
screen.setFont(new Font("SansSerif", Font.BOLD, 14)); screen.setBorder(new EmptyBorder(12, 0, 12, 0));
cinema.add(screen, BorderLayout.NORTH); JPanel seats = new JPanel(new GridLayout(5, 8, 10, 10));
seats.setBackground(PANEL); seats.setBorder(new EmptyBorder(15, 25, 10, 25));
for (int r = 0; r < 5; r++) { for (int c = 0; c < 8; c++) {
String position = code(r, c); JButton b = new JButton(position);
b.setFont(new Font("SansSerif", Font.BOLD, 13)); b.setOpaque(true);
b.setFocusPainted(false); b.setBorder(new LineBorder(new Color(75, 88, 120), 1, true));
b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); b.addActionListener(e -> {
if (!selected.add(position)) selected.remove(position); updateSeats(); } );
seatButtons[r][c] = b; seats.add(b);
} }
cinema.add(seats, BorderLayout.CENTER); JPanel legend = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 4));
legend.setBackground(PANEL); legend.add(legendItem(TEAL, "Available"));
legend.add(legendItem(ROSE, "Booked")); legend.add(legendItem(PURPLE, "Selected"));
cinema.add(legend, BorderLayout.SOUTH); p.add(cinema, BorderLayout.CENTER);
JPanel bottom = bar(); bottom.add(label("Select your seats and confirm your booking."));
bottom.add(button("CONFIRM BOOKING", this::book)); p.add(bottom, BorderLayout.SOUTH);
return p; }
JPanel legendItem(Color color, String text) { JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
p.setOpaque(false); JLabel swatch = new JLabel("   ");
swatch.setOpaque(true); swatch.setBackground(color);
swatch.setBorder(new LineBorder(Color.WHITE, 1)); p.add(swatch);
JLabel l = label(text); p.add(l);
return p; }
JPanel foodTab() { JPanel p = page();
JPanel top = new JPanel(new BorderLayout(12, 12)); top.setBackground(BG);
top.add(section("Food & refreshments", "Add cinema snacks to your cart and place an order."), BorderLayout.NORTH); JPanel controls = bar();
controls.add(label("FOOD ITEM")); foodBox.setPreferredSize(new Dimension(260, 36));
controls.add(foodBox); controls.add(label("QUANTITY"));
quantity.setPreferredSize(new Dimension(75, 36)); controls.add(quantity);
controls.add(button("ADD TO CART", this::addCart)); top.add(controls, BorderLayout.SOUTH);
p.add(top, BorderLayout.NORTH); JScrollPane scroll = new JScrollPane(foodDetails);
scroll.setBorder(new LineBorder(new Color(54, 67, 98), 1, true)); p.add(scroll, BorderLayout.CENTER);
JPanel bottom = bar(); bottom.add(label("BOOKING ID (OPTIONAL)"));
bottom.add(foodBookingId); bottom.add(button("PLACE ORDER", this::placeFood));
bottom.add(button("PROCESS FIFO", this::processFood)); bottom.add(button("ADVANCE STATUS", this::advanceFood));
p.add(bottom, BorderLayout.SOUTH); return p;
} JPanel recordsTab() {
JPanel p = page(); JPanel top = new JPanel(new BorderLayout(12, 12));
top.setBackground(BG); top.add(section("Booking records", "Find receipts, cancel bookings, undo cancellations and view history."), BorderLayout.NORTH);
JPanel controls = bar(); controls.add(label("BOOKING / FOOD ID"));
controls.add(bookingId); controls.add(button("FIND RECEIPT", () -> details.setText(receipt(bookingId.getText().trim()))));
controls.add(button("CANCEL", this::cancel)); controls.add(button("UNDO", this::undo));
top.add(controls, BorderLayout.SOUTH); p.add(top, BorderLayout.NORTH);
JScrollPane scroll = new JScrollPane(details); scroll.setBorder(new LineBorder(new Color(54, 67, 98), 1, true));
p.add(scroll, BorderLayout.CENTER); JPanel bottom = bar();
bottom.add(button("BOOKING HISTORY", this::history)); bottom.add(button("FOOD STATUS", this::foodStatus));
bottom.add(button("SAVE RECEIPT", this::export)); p.add(bottom, BorderLayout.SOUTH);
return p; }
JPanel adminTab() { JPanel p = page();
p.add(section("Administration", "Manage movies, showtimes, food inventory and movie search."), BorderLayout.NORTH); JPanel actions = new JPanel(new GridLayout(2, 2, 16, 16));
actions.setBackground(BG); actions.setBorder(new EmptyBorder(25, 45, 25, 45));
actions.add(adminButton("＋  ADD MOVIE", this::addMovie)); actions.add(adminButton("＋  ADD SHOWTIME", this::addShow));
actions.add(adminButton("＋  ADD FOOD ITEM", this::addFood)); actions.add(adminButton("⌕  SEARCH MOVIE", this::searchMovie));
JPanel center = new JPanel(new GridBagLayout()); center.setBackground(BG);
center.add(actions); p.add(center, BorderLayout.CENTER);
return p; }
JButton adminButton(String text, Runnable action) { JButton b = button(text, action);
b.setPreferredSize(new Dimension(250, 90)); b.setBackground(PANEL2);
b.setBorder(new CompoundBorder(new LineBorder(new Color(72, 85, 121), 1, true), new EmptyBorder(20, 20, 20, 20))); return b;
} void refresh() {
Show old = (Show) showBox.getSelectedItem(); showBox.removeAllItems();
foodBox.removeAllItems(); for (Show s : data.shows) showBox.addItem(s);
for (Food f : data.foods) foodBox.addItem(f); if (old != null) showBox.setSelectedItem(old);
updateSeats(); showCart();
} void updateSeats() {
Show s = (Show) showBox.getSelectedItem(); for (int r = 0; r < 5; r++) {
for (int c = 0; c < 8; c++) { JButton b = seatButtons[r][c];
if (b == null) continue; boolean taken = s != null && s.seats[r][c];
boolean pick = selected.contains(code(r, c)); b.setEnabled(s != null && !taken);
b.setBackground(taken ? ROSE : pick ? PURPLE : new Color(37, 135, 111)); b.setForeground(WHITE);
} }
} void book() {
Show s = (Show) showBox.getSelectedItem(); if (s == null || selected.isEmpty() || name.getText().trim().isEmpty()) throw new IllegalArgumentException("Enter a customer name and select at least one seat.");
for (String x : selected) if (s.seats[row(x)][col(x)]) throw new IllegalArgumentException("Seat occupied: " + x); Booking b = new Booking("B" + ++data.bookingNumber, name.getText().trim(), s, new ArrayList<>(selected));
for (String x : selected) s.seats[row(x)][col(x)] = true; data.hash.put(b);
data.history.add(b); name.setText("");
selected.clear(); bookingId.setText(b.id);
changed(); details.setText(receipt(b.id));
tabs.setSelectedIndex(2); }
void addCart() { Food f = (Food) foodBox.getSelectedItem();
if (f == null) return; int n = (Integer) quantity.getValue();
int count = n; for (Cart x : cart) if (x.food == f) count += x.qty;
if (count > f.stock) throw new IllegalArgumentException("Not enough stock."); for (Cart x : cart) {
if (x.food == f) { x.qty += n;
showCart(); return;
} }
cart.add(new Cart(f, n)); showCart();
} void showCart() {
StringBuilder text = new StringBuilder("                 YOUR FOOD CART\n"); text.append("--------------------------------------------------\n\n");
int total = 0; for (Cart x : cart) {
text.append(String.format("%-24s x %-3d Rs. %,d%n", x.food.name, x.qty, x.total())); total += x.total();
} text.append("\n--------------------------------------------------\n");
text.append("TOTAL: Rs. ").append(total); foodDetails.setText(text.toString());
} void placeFood() {
String id = foodBookingId.getText().trim(); Booking b = id.isEmpty() ? null : data.hash.get(id);
if (!id.isEmpty() && (b == null || !b.active)) throw new IllegalArgumentException("Booking ID not active."); if (cart.isEmpty()) throw new IllegalArgumentException("Cart is empty.");
for (Cart x : cart) if (x.qty > x.food.stock) throw new IllegalArgumentException("Not enough stock."); for (Cart x : cart) x.food.stock -= x.qty;
Order o = new Order("F" + ++data.orderNumber, b, new ArrayList<>(cart)); data.orders.add(o);
data.queue.add(o); cart.clear();
foodBookingId.setText(""); bookingId.setText(o.id);
changed(); details.setText(receipt(o.id));
tabs.setSelectedIndex(2); }
void processFood() { Order o = data.queue.poll();
if (o == null) throw new IllegalArgumentException("Queue is empty."); o.status = "Preparing";
changed(); JOptionPane.showMessageDialog(this, o.id + " → Preparing");
} void advanceFood() {
String id = JOptionPane.showInputDialog(this, "Food order ID:"); if (id == null) return;
Order o = data.order(id.trim()); if (o == null) throw new IllegalArgumentException("Order not found.");
if (o.status.equals("Preparing")) o.status = "Ready"; else if (o.status.equals("Ready")) o.status = "Collected";
else throw new IllegalArgumentException("Process pending orders using FIFO first."); changed();
JOptionPane.showMessageDialog(this, o.id + " → " + o.status); }
void cancel() { Booking b = data.hash.get(bookingId.getText().trim());
if (b == null || !b.active) throw new IllegalArgumentException("Active booking not found."); for (String x : b.seats) b.show.seats[row(x)][col(x)] = false;
b.active = false; data.undo.push(b);
changed(); details.setText(receipt(b.id));
} void undo() {
Booking b = data.undo.peek(); if (b == null) throw new IllegalArgumentException("Nothing to undo.");
for (String x : b.seats) if (b.show.seats[row(x)][col(x)]) throw new IllegalArgumentException("Seat rebooked; cannot undo."); data.undo.pop();
for (String x : b.seats) b.show.seats[row(x)][col(x)] = true; b.active = true;
bookingId.setText(b.id); changed();
details.setText(receipt(b.id)); }
String receipt(String id) { Booking b = data.hash.get(id);
Order one = data.order(id); if (b == null && one == null) throw new IllegalArgumentException("ID not found.");
if (b == null && one.booking != null) return receipt(one.booking.id); int total = 0;
StringBuilder text = new StringBuilder(); text.append("              CINEMADESK RECEIPT\n");
text.append("================================================\n"); if (b != null) {
int price = b.active ? b.seats.size() * b.show.price : 0; total += price;
text.append("Customer : ").append(b.name).append("\n"); text.append("Movie    : ").append(b.show.movie.name).append("\n");
text.append("Showtime : ").append(b.show.time).append("\n"); text.append("Seats    : ").append(b.seats).append("\n");
text.append("Tickets  : Rs. ").append(price).append("\n"); text.append("Status   : ").append(b.active ? "Active" : "Cancelled").append("\n");
} for (Order o : data.orders) {
if (b != null ? o.booking == b : o == one) { text.append("\nFood Order ").append(o.id).append(" [").append(o.status).append("]\n");
for (Cart x : o.items) { text.append(x.food.name).append(" x ").append(x.qty).append(" = Rs. ").append(x.total()).append("\n");
} total += o.total();
} }
text.append("\n================================================\n"); text.append("TOTAL: Rs. ").append(total).append("\n");
text.append("Demo payment only. Thank you for choosing CinemaDesk!"); return text.toString();
} void history() {
StringBuilder t = new StringBuilder("BOOKING HISTORY\n\n"); for (BookingList.Node n = data.history.head; n != null; n = n.next) {
Booking b = n.value; t.append(b.id).append(" | ").append(b.name).append(" | ").append(b.active ? "Active" : "Cancelled").append("\n");
} details.setText(t.toString());
} void foodStatus() {
StringBuilder t = new StringBuilder("FOOD ORDERS\n\n"); for (Order o : data.orders) t.append(o.id).append(" | ").append(o.status).append(" | Rs. ").append(o.total()).append("\n");
details.setText(t.toString()); }
void export() { JFileChooser chooser = new JFileChooser();
chooser.setSelectedFile(new File("receipt.txt")); if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
try (PrintWriter w = new PrintWriter(chooser.getSelectedFile())) { w.print(details.getText());
} catch (IOException ex) {
throw new IllegalArgumentException("Could not save receipt."); }
} String ask(String prompt) {
return JOptionPane.showInputDialog(this, prompt); }
void addMovie() { String n = ask("Movie title:");
if (n == null || n.trim().isEmpty()) return; data.movies.add(new Movie(n.trim()));
changed(); }
void addShow() { if (data.movies.isEmpty()) throw new IllegalArgumentException("Add a movie first.");
Movie m = (Movie) JOptionPane.showInputDialog(this, "Choose movie:", "Add showtime", JOptionPane.QUESTION_MESSAGE, null, data.movies.toArray(), data.movies.get(0)); if (m == null) return;
String time = ask("Show time:"); if (time == null || time.trim().isEmpty()) return;
String value = ask("Ticket price:"); if (value == null) return;
int price = Integer.parseInt(value.trim()); if (price <= 0) throw new IllegalArgumentException("Price must be positive.");
data.shows.add(new Show(m, time.trim(), price)); changed();
} void addFood() {
String n = ask("Food name:"); if (n == null || n.trim().isEmpty()) return;
String p = ask("Price:"); if (p == null) return;
String s = ask("Stock:"); if (s == null) return;
int price = Integer.parseInt(p.trim()); int stock = Integer.parseInt(s.trim());
if (price <= 0 || stock < 0) throw new IllegalArgumentException("Invalid price or stock."); data.foods.add(new Food(n.trim(), price, stock));
changed(); }
void searchMovie() { String target = ask("Enter movie title to search:");
if (target == null || target.trim().isEmpty()) return; for (Movie movie : data.movies) {
if (movie.name.equalsIgnoreCase(target.trim())) { JOptionPane.showMessageDialog(this, "Movie found: " + movie.name, "Search Result", JOptionPane.INFORMATION_MESSAGE);
return; }
} JOptionPane.showMessageDialog(this, "Movie not found.", "Search Result", JOptionPane.INFORMATION_MESSAGE);
} void save() {
try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(SAVE_FILE))) { out.writeObject(data);
} catch (IOException ex) {
JOptionPane.showMessageDialog(this, "Could not save data."); }
} static Store load() {
try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(SAVE_FILE))) { return (Store) in.readObject();
} catch (Exception ex) {
return Store.sample(); }
} static class Movie implements Serializable {
String name; Movie(String n) {
name = n; }
public String toString() { return name;
} }
static class Show implements Serializable { Movie movie;
String time; int price;
boolean[][] seats = new boolean[5][8]; Show(Movie m, String t, int p) {
movie = m; time = t;
price = p; }
public String toString() { return movie.name + " | " + time + " | Rs. " + price;
} }
static class Food implements Serializable { String name;
int price, stock; Food(String n, int p, int s) {
name = n; price = p;
stock = s; }
public String toString() { return name + " (Rs. " + price + ", stock " + stock + ")";
} }
static class Booking implements Serializable { String id, name;
Show show; ArrayList<String> seats;
boolean active = true; Booking(String id, String name, Show s, ArrayList<String> seats) {
this.id = id; this.name = name;
show = s; this.seats = seats;
} }
static class Cart implements Serializable { Food food;
int qty; Cart(Food f, int n) {
food = f; qty = n;
} int total() {
return food.price * qty; }
} static class Order implements Serializable {
String id, status = "Pending"; Booking booking;
ArrayList<Cart> items; Order(String id, Booking b, ArrayList<Cart> list) {
this.id = id; booking = b;
items = list; }
int total() { int sum = 0;
for (Cart x : items) sum += x.total(); return sum;
} }
static class BookingHash implements Serializable { static class Node implements Serializable {
Booking b; Node next;
Node(Booking b, Node n) { this.b = b;
next = n; }
} Node[] bucket = new Node[53];
int index(String id) { return (id.hashCode() & 0x7fffffff) % bucket.length;
} void put(Booking b) {
int i = index(b.id); bucket[i] = new Node(b, bucket[i]);
} Booking get(String id) {
for (Node n = bucket[index(id)]; n != null; n = n.next) if (n.b.id.equals(id)) return n.b; return null;
} }
static class BookingList implements Serializable { static class Node implements Serializable {
Booking value; Node next;
Node(Booking b, Node n) { value = b;
next = n; }
} Node head;
void add(Booking b) { head = new Node(b, head);
} }
static class FoodQueue implements Serializable { static class Node implements Serializable {
Order value; Node next;
Node(Order o) { value = o;
} }
Node first, last; void add(Order o) {
Node n = new Node(o); if (last == null) first = last = n;
else { last.next = n;
last = n; }
} Order poll() {
if (first == null) return null; Order o = first.value;
first = first.next; if (first == null) last = null;
return o; }
} static class UndoStack implements Serializable {
static class Node implements Serializable { Booking b;
Node next; Node(Booking b, Node n) {
this.b = b; next = n;
} }
Node top; void push(Booking b) {
top = new Node(b, top); }
Booking peek() { return top == null ? null : top.b;
} Booking pop() {
Booking b = peek(); if (top != null) top = top.next;
return b; }
} static class Store implements Serializable {
ArrayList<Movie> movies = new ArrayList<>(); ArrayList<Show> shows = new ArrayList<>();
ArrayList<Food> foods = new ArrayList<>(); ArrayList<Order> orders = new ArrayList<>();
BookingHash hash = new BookingHash(); BookingList history = new BookingList();
FoodQueue queue = new FoodQueue(); UndoStack undo = new UndoStack();
int bookingNumber = 1000, orderNumber = 500; Order order(String id) {
for (Order o : orders) if (o.id.equals(id)) return o; return null;
} static Store sample() {
Store s = new Store(); Movie a = new Movie("The Last Journey");
Movie b = new Movie("Code of Tomorrow"); s.movies.add(a);
s.movies.add(b); s.shows.add(new Show(a, "4:00 PM", 800));
s.shows.add(new Show(a, "7:00 PM", 950)); s.shows.add(new Show(b, "6:00 PM", 900));
s.foods.add(new Food("Popcorn", 450, 100)); s.foods.add(new Food("Cold Drink", 200, 100));
s.foods.add(new Food("Nachos", 500, 50)); return s;
} }
public static void main(String[] args) { try {
UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel"); }
catch (Exception ignored) { }
SwingUtilities.invokeLater(() -> new CinemaTicketSystem().setVisible(true)); }
}
