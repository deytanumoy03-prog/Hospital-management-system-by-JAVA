package hospital.repository;

import hospital.database.DBConnection;
import hospital.exceptions.DuplicateRecordException;
import hospital.exceptions.RecordNotFoundException;
import hospital.interfaces.IRepository;
import hospital.model.Patient;

import java.sql.*;
import java.util.*;

public class PatientRepository implements IRepository<Patient, Integer> {

    // Get database connection
    private Connection getConnection() {
        Connection con = DBConnection.getConnection();

        if (con == null) {
            throw new IllegalStateException("Unable to connect to MySQL.");
        }

        return con;
    }

    // 1. SAVE PATIENT
    @Override
    public void save(Patient patient) {

        String sql = "INSERT INTO patients (id, name, age, phone, ailment, blood_group) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, patient.getId());
            ps.setString(2, patient.getName());
            ps.setInt(3, patient.getAge());
            ps.setString(4, patient.getPhone());
            ps.setString(5, patient.getAilment());
            ps.setString(6, patient.getBloodGroup());

            ps.executeUpdate();

        } catch (SQLException e) {

            if ("23000".equals(e.getSQLState())) {
                throw new DuplicateRecordException(
                    "Patient ID " + patient.getId() + " already exists."
                );
            }

            throw new RuntimeException("Error saving patient.", e);
        }
    }

    // 2. DISPLAY ALL PATIENTS
    @Override
    public List<Patient> findAll() {

        List<Patient> patients = new ArrayList<>();

        String sql = "SELECT * FROM patients";

        try (Connection con = getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                Patient patient = new Patient(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getInt("age"),
                    rs.getString("phone"),
                    rs.getString("ailment"),
                    rs.getString("blood_group")
                );

                patients.add(patient);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving patients.", e);
        }

        return patients;
    }

    // 3. FIND PATIENT BY ID
    @Override
    public Optional<Patient> findById(Integer id) {

        String sql = "SELECT * FROM patients WHERE id = ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Patient patient = new Patient(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getString("phone"),
                        rs.getString("ailment"),
                        rs.getString("blood_group")
                    );

                    return Optional.of(patient);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error finding patient.", e);
        }

        return Optional.empty();
    }

    // 4. UPDATE PATIENT
    @Override
    public void update(Integer id, Patient patient) {

        if (!id.equals(patient.getId())) {
            throw new IllegalArgumentException(
                "Patient ID must match searched ID."
            );
        }

        String sql = "UPDATE patients SET name=?, age=?, phone=?, ailment=?, blood_group=? WHERE id=?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, patient.getName());
            ps.setInt(2, patient.getAge());
            ps.setString(3, patient.getPhone());
            ps.setString(4, patient.getAilment());
            ps.setString(5, patient.getBloodGroup());
            ps.setInt(6, id);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new RecordNotFoundException(
                    "No patient found with ID " + id + "."
                );
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error updating patient.", e);
        }
    }

    // 5. DELETE PATIENT
    @Override
    public void delete(Integer id) {

        String sql = "DELETE FROM patients WHERE id = ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new RecordNotFoundException(
                    "No patient found with ID " + id + "."
                );
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error deleting patient.", e);
        }
    }
}