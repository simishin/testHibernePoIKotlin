package ms67i.testhibernepoikotlin

import javafx.fxml.FXML
import javafx.scene.control.Label
import ms67i.DAO.ConnectSecDBase

class HelloController {
    @FXML
    private lateinit var welcomeText: Label

    @FXML
    private fun onHelloButtonClick() {
        welcomeText.text = "Welcome to JavaFX Application!"
        val con = ConnectSecDBase()
        con.prnTableList()
        con.close()
//        read(connectDbq())
//        testConnect()
    }
}