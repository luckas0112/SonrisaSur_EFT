package cl.duoc.sonrisasur;

import cl.duoc.sonrisasur.controller.MainController;
import cl.duoc.sonrisasur.dao.PacienteMySQLDAO;
import cl.duoc.sonrisasur.dao.TratamientoMySQLDAO;
import cl.duoc.sonrisasur.repository.TratamientoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

/**
 * Aplicación JavaFX. Es el único lugar donde se eligen las implementaciones
 * concretas del acceso a datos: aquí se arman las capas
 * (DAO → Repository → Controller) y se muestra la vista principal.
 */
public class App extends Application {

    private static final String VISTA_PRINCIPAL = "/cl/duoc/sonrisasur/view/main-view.fxml";
    private static final String HOJA_ESTILOS = "/cl/duoc/sonrisasur/css/estilos.css";

    @Override
    public void start(Stage stage) throws Exception {
        URL vista = App.class.getResource(VISTA_PRINCIPAL);
        if (vista == null) {
            throw new IllegalStateException("No se encontró la vista principal: " + VISTA_PRINCIPAL);
        }

        // El Repository recibe las implementaciones concretas de los DAO.
        TratamientoRepository repositorio =
                new TratamientoRepository(new TratamientoMySQLDAO(), new PacienteMySQLDAO());

        // El controlador recibe el Repository; nunca conoce los DAO.
        FXMLLoader cargador = new FXMLLoader(vista);
        cargador.setControllerFactory(clase -> new MainController(repositorio));
        Parent raiz = cargador.load();

        Scene escena = new Scene(raiz);
        escena.getStylesheets().add(App.class.getResource(HOJA_ESTILOS).toExternalForm());

        stage.setTitle("Clínica Dental SonrisaSur");
        stage.setMinWidth(900);
        stage.setMinHeight(560);
        stage.setScene(escena);
        stage.show();
    }
}
