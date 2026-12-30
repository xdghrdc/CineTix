package com.cinetix.repository;

import com.cinetix.model.Schedule;
import com.cinetix.util.DatabaseConnection;
import java.sql.*;
import java.util.*;

public class ScheduleDAO {
    private static final String SELECT =
        "SELECT s.id, s.studio_id, st.name, st.studio_type, f.title, c.name, "
      + "s.show_date, s.show_time, s.base_price FROM schedules s "
      + "JOIN studios st ON st.id = s.studio_id JOIN cinemas c ON c.id = st.cinema_id "
      + "JOIN films f ON f.id = s.film_id WHERE TIMESTAMP(s.show_date, s.show_time) > NOW() ";

    // filmId / cinemaId boleh null (artinya semua)
    public List<Schedule> findUpcoming(String filmId, String cinemaId) throws SQLException {
        String sql = SELECT + "AND (? IS NULL OR s.film_id = ?) AND (? IS NULL OR c.id = ?) "
                   + "ORDER BY s.show_date, f.title, s.show_time";
        return query(sql, filmId, filmId, cinemaId, cinemaId);
    }

    public Schedule findById(String id) throws SQLException {
        List<Schedule> list = query(SELECT + "AND s.id = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    private List<Schedule> query(String sql, String... params) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setString(i + 1, params[i]);
            try (ResultSet r = ps.executeQuery()) {
                List<Schedule> list = new ArrayList<>();
                while (r.next()) {
                    list.add(new Schedule(r.getString(1), r.getString(2), r.getString(3),
                        r.getString(4), r.getString(5), r.getString(6),
                        r.getDate(7).toLocalDate().atTime(r.getTime(8).toLocalTime()),
                        r.getDouble(9)));
                }
                return list;
            }
        }
    }
}
