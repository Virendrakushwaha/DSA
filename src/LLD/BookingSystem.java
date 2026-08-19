package LLD;

//locking seat
//idempotency

//FR
//1.User should be able to book seat , more seats
//2.User should be cancel seat booking
//3.user should be able to search for available seats
//4.Avoid double booking
//5.Support multiple Payment Method

//NFR
//1.Extensible
//2.follow SOLID principle
//3.Thread Safety

//Entities
//1.User
//2.Show
//3.Cinema
//4.Screen
//5.ShowSeat
//6.Payment
//7.Booking Status
//8.ShowSeat Status
//9.Booking Service
//Ticket
//Seat
//SeatType

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

class User1{
    String ticketId;
    BookingStatus bookingStatus;
}

class Cinema{
    List<Screen> screens;
}

class Screen{
    List<Show> shows;
}

class ShowSeat{
    String showSeatId;
    Seat seat;
    Show show;

    AtomicReference<ShowSeatStaus> status = new AtomicReference<>(ShowSeatStaus.UNLOCKED);
    boolean tryAndLock(){
        return status.compareAndSet(ShowSeatStaus.UNLOCKED,ShowSeatStaus.LOCKED);
    }

    public String getShowSeatId() {
        return showSeatId;
    }

    public void setShowSeatId(String showSeatId) {
        this.showSeatId = showSeatId;
    }

    public Seat getSeat() {
        return seat;
    }

    public void setSeat(Seat seat) {
        this.seat = seat;
    }

    public Show getShow() {
        return show;
    }

    public void setShow(Show show) {
        this.show = show;
    }

    public ShowSeatStaus getShowSeatStaus() {
        return showSeatStaus;
    }

    public void setShowSeatStaus(ShowSeatStaus showSeatStaus) {
        this.showSeatStaus = showSeatStaus;
    }

    ShowSeatStaus showSeatStaus;
}

class Show{
    String showId;
    Screen screen;
    LocalDateTime startTime;
    LocalDateTime endTime;
    ConcurrentHashMap<String,ShowSeat> showSeat;

    boolean lockedSeat(List<ShowSeat> showSeats){
        List<ShowSeat> lockSeat = new ArrayList<>();
        for(ShowSeat st : showSeats){
            if(st.tryAndLock()){
                lockSeat.add(st);
            }
            else{
                for(ShowSeat ss : lockSeat){
                    ss.setShowSeatStaus(ShowSeatStaus.UNLOCKED);
                }
                return false;
            }

        }
        return true;
    }

    void unlockedSeat(List<ShowSeat> showSeats){
        for(ShowSeat st : showSeats){
            st.setShowSeatStaus(ShowSeatStaus.UNLOCKED);
        }
    }

    void bookedSeat(List<ShowSeat> showSeats){
        for(ShowSeat st : showSeats){
            st.setShowSeatStaus(ShowSeatStaus.BOOKED);
        }
    }

    boolean checkAvailabilty(List<ShowSeat> showSeats){
        for(ShowSeat st : showSeats){
            if(st.getShowSeatStaus().equals(ShowSeatStaus.LOCKED))
                return false;
        }

        return true;
    }
}

class Ticket{
    String bookingId;
    User user;
    Show show;
    List<ShowSeat> showSeats;
}

class Seat{
    String seatId;
    SeatType seatType;
}

interface Payment1{
    String createPayment(Double amount,String bookingId);
}

class UPI implements Payment1{

    @Override
    public String createPayment(Double amount, String bookingId) {
        //do txn and return booking Id
        return UUID.randomUUID().toString();
    }
}

class CardPayment implements Payment1{

    @Override
    public String createPayment(Double amount, String bookingId) {
        //do txn and return booking Id
        return UUID.randomUUID().toString();
    }
}

class PaymentFactory{

}

interface PaymentRepository{
   // String createPayment(Double amount,Payment)
}

enum BookingStatus{
    CONFIRMED,FAILED
}
enum ShowSeatStaus{LOCKED,UNLOCKED,BOOKED}
enum SeatType{PLATINUM,GOLD,SILVER}

interface BookingRepository{
    BookingTicketResponse bookTicket(User user,Cinema cinema,List<ShowSeat> showSeats,LocalDateTime startTime,double amount);
}

class BookingService implements BookingRepository{
     Show show = new Show();
     Payment1 payment = new UPI();

    @Override
    public BookingTicketResponse bookTicket(User user,Cinema cinema, List<ShowSeat> showSeats, LocalDateTime startTime,double amount) {
        BookingTicketResponse response = new BookingTicketResponse();
        if (!show.lockedSeat(showSeats)) {
            response.setBookingStatus(BookingStatus.FAILED.name());
            response.setResponseCode(400);
            return response;   // someone else already holds at least one of these seats
        }
        try {
            String bookingId = UUID.randomUUID().toString();
            String txnId = payment.createPayment(amount, bookingId);
            show.bookedSeat(showSeats);      // BOOKED — no unlockedSeat() call after this
            response.setBookingStatus(BookingStatus.CONFIRMED.name());
            response.setBookingId(bookingId);
            response.setTxnId(txnId);
            response.setResponseCode(200);
            return response;
        } catch (Exception paymentFailure) {
            show.unlockedSeat(showSeats);    // release the lock ONLY when payment actually fails
            response.setBookingStatus(BookingStatus.FAILED.name());
            response.setResponseCode(400);
            return response;
        }

    }
}

class BookingTicketResponse {
    String bookingId;
    String bookingStatus;

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public String getBookingStatus() {
        return bookingStatus;
    }

    public void setBookingStatus(String bookingStatus) {
        this.bookingStatus = bookingStatus;
    }

    public String getTxnId() {
        return txnId;
    }

    public void setTxnId(String txnId) {
        this.txnId = txnId;
    }

    public int getResponseCode() {
        return responseCode;
    }

    public void setResponseCode(int responseCode) {
        this.responseCode = responseCode;
    }

    String txnId;
    int responseCode;
}

public class BookingSystem {
    static void main() {

    }
}
