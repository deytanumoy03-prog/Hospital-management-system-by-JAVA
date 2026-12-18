package hospital.repository;

import hospital.database.DBConnection;
import hospital.exceptions.DuplicateRecordException;
import hospital.exceptions.RecordNotFoundException;
import hospital.interfaces.IRepository;
import hospital.model.Doctor;

import java.sql.*;
import java.util.*;

public class DoctorRepository implements IRepository<Doctor, Integer> {

    private Connection getConnection() {
        Connection con = DBConnection.getConnection();

        if (con == null) {
            throw new IllegalStateException("Unable to connect to MySQL.");
        }

        return con;
    }

    // 1. SAVE DOCTOR
    @Override
    public void save(Doctor doctor) {

        String sql = "INSERT INTO doctors " +
            "(id, name, age, phone, specialization, room_number) " +
            "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, doctor.getId());
            ps.setString(2, doctor.getName());
            ps.setInt(3, doctor.getAge());
            ps.setString(4, doctor.getPhone());
            ps.setString(5, doctor.getSpecialization());
            ps.setString(6, doctor.getRoomNumber());

            ps.executeUpdate();

        } catch (SQLException e) {

            if ("23000".equals(e.getSQLState())) {
                throw new DuplicateRecordException(
                    "Doctor ID " + doctor.getId() + " already exists."
                );
            }

            throw new RuntimeException("Error saving doctor.", e);
        }
    }

    // 2. DISPLAY ALL DOCTORS
    @Override
    public List<Doctor> findAll() {

        List<Doctor> doctors = new ArrayList<>();

        String sql = "SELECT * FROM doctors";

        try (Connection con = getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                Doctor doctor = new Doctor(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getInt("age"),
                    rs.getString("phone"),
                    rs.getString("specialization"),
                    rs.getString("room_number")
                );

                doctors.add(doctor);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving doctors.", e);
        }

        return doctors;
    }

    // 3. FIND DOCTOR BY ID
    @Override
    public Optional<Doctor> findById(Integer id) {

        String sql = "SELECT * FROM doctors WHERE id = ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Doctor doctor = new Doctor(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getString("phone"),
                        rs.getString("specialization"),
                        rs.getString("room_number")
                    );

                    return Optional.of(doctor);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error finding doctor.", e);
        }

        return Optional.empty();
    }

    // 4. UPDATE DOCTOR
    @Override
    public void update(Integer id, Doctor doctor) {

        if (!id.equals(doctor.getId())) {
            throw new IllegalArgumentException(
                "Doctor ID must match searched ID."
            );
        }

        String sql = "UPDATE doctors SET " +
            "name=?, age=?, phone=?, specialization=?, room_number=? " +
            "WHERE id=?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, doctor.getName());
            ps.setInt(2, doctor.getAge());
            ps.setString(3, doctor.getPhone());
            ps.setString(4, doctor.getSpecialization());
            ps.setString(5, doctor.getRoomNumber());
            ps.setInt(6, id);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new RecordNotFoundException(
                    "No doctor found with ID " + id + "."
                );
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error updating doctor.", e);
        }
    }

    // 5. DELETE DOCTOR
    @Override
    public void delete(Integer id) {

        String sql = "DELETE FROM doctors WHERE id = ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new RecordNotFoundException(
                    "No doctor found with ID " + id + "."
                );
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error deleting doctor.", e);
        }
    }
}