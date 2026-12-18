package hospital;
import hospital.controller.HospitalController;
import hospital.repository.*;
import hospital.view.SwingView;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {

        PatientRepository patientRepository =
            new PatientRepository();

        DoctorRepository doctorRepository =
            new DoctorRepository();

        HospitalController controller =
            new HospitalController(
                patientRepository,
                doctorRepository
            );

        SwingUtilities.invokeLater(() -> {
            SwingView gui = new SwingView(controller);
            gui.setVisible(true);
        });
    }
}