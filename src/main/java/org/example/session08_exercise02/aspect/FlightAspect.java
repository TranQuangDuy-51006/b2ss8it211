package org.example.session08_exercise02.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;
import org.example.session08_exercise02.model.entity.ErrorLog;
import org.example.session08_exercise02.model.entity.Ticket;
import org.example.session08_exercise02.repository.ErrorLogRepository;
import org.example.session08_exercise02.repository.FlightRepository;
import org.example.session08_exercise02.repository.TicketRepository;

import java.time.LocalDateTime;

@Aspect
@Component
public class FlightAspect {

    private final FlightRepository flightRepository;
    private final TicketRepository ticketRepository;
    private final ErrorLogRepository errorLogRepository;

    public FlightAspect(FlightRepository flightRepository, TicketRepository ticketRepository, ErrorLogRepository errorLogRepository) {
        this.flightRepository = flightRepository;
        this.ticketRepository = ticketRepository;
        this.errorLogRepository = errorLogRepository;
    }

    @Around("execution(* org.example.session08_exercise02.service.BookingService.bookTicket(..))")
    public Object sanitizePassengerName(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();

        if (args.length >= 2 && args[1] instanceof String) {
            String rawName = (String) args[1];
            if (rawName != null) {
                String sanitizedName = rawName.trim().toUpperCase();
                System.out.println("AOP SANITIZATION: Chuẩn hóa tên [" + rawName + "] -> [" + sanitizedName + "]");
                args[1] = sanitizedName;
            }
        }

        return joinPoint.proceed(args);
    }

    @Before("execution(* org.example.session08_exercise02.service.BookingService.cancelTicket(..)) && args(ticketId)")
    public void enforceCancellationRule(JoinPoint joinPoint, Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thông tin vé máy bay có ID: " + ticketId));

        boolean isShorterThan24Hours = flightRepository.isDepartureWithin24Hours(ticket.getFlightId());

        if (isShorterThan24Hours) {
            System.out.println("AOP SECURITY RULE: Từ chối hủy vé ID [" + ticketId + "] do sát giờ bay (< 24h).");
            throw new RuntimeException("Quy định hệ thống: Không được phép hủy vé máy bay sát giờ khởi hành dưới 24 tiếng!");
        }
    }

    @AfterThrowing(pointcut = "execution(* org.example.session08_exercise02.service.BookingService.*(..))", throwing = "ex")
    public void logFailure(JoinPoint joinPoint, Throwable ex) {
        String method = joinPoint.getSignature().getName();

        ErrorLog errorLog = ErrorLog.builder()
                .timestamp(LocalDateTime.now())
                .methodName(method)
                .exceptionMessage(ex.getMessage())
                .build();

        errorLogRepository.save(errorLog);
        System.out.println("AOP FAILURE LOGGING: Đã tự động bắt Exception lỗi từ hàm '" + method + "' và lưu dữ liệu vào bảng error_logs.");
    }
}