package com.cinetix.service;

import com.cinetix.repository.*;
import com.cinetix.exception.*;
import com.cinetix.model.*;
import java.sql.SQLException;
import java.util.*;

public class ScheduleService {
    private final ScheduleDAO scheduleDAO = new ScheduleDAO();
    private final SeatDAO seatDAO = new SeatDAO();

    public List<Schedule> getSchedules(String filmId, String cinemaId) throws SQLException {
        return scheduleDAO.findUpcoming(filmId, cinemaId);
    }

    public Schedule getSchedule(String id) throws SQLException, AppException {
        Schedule s = scheduleDAO.findById(id);
        if (s == null) throw new AppException("Jadwal tidak ditemukan.", "NOT_FOUND");
        for (String code : seatDAO.findBookedCodes(id)) s.reserve(code);
        return s;
    }

    public List<Seat> getSeats(Schedule s) throws SQLException {
        return seatDAO.findByStudio(s.getStudioId());
    }

    public List<Seat> selectSeats(Schedule s, String[] ids) throws SQLException, AppException {
        if (ids == null || ids.length == 0)
            throw new AppException("Pilih minimal satu kursi.", "NO_SEAT");
        Set<String> wanted = new HashSet<>(Arrays.asList(ids));
        List<Seat> selected = new ArrayList<>();
        for (Seat seat : getSeats(s)) {
            if (!wanted.contains(seat.getId())) continue;
            if (!s.isSeatAvailable(seat.getCode()))
                throw new SeatUnavailableException(seat.getCode());
            selected.add(seat);
        }
        if (selected.size() != wanted.size())
            throw new AppException("Kursi tidak valid untuk studio ini.", "INVALID_SEAT");
        return selected;
    }
}
