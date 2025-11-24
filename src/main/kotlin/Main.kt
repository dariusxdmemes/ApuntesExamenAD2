import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException


const val URL_BD = "jdbc:sqlite:src/main/resources/peces.sqlite"

fun main() {
    Menus.menuPrincipal()
}

object Menus {
    fun menuPrincipal() {
        var isRunning = true

        while (isRunning) {
            println("\nPECES\n")
            println("1. Mostrar todos los peces")
            println("2. Mostrar un pez")
            println("3. Llevar peces a un acuario (TRANSACCION)")
            println("4. Añadir un pez")
            println("5. Modificar un pez")
            println("6. Eliminar un pez")
            println("0. Salir")
            print("\nSelecciona una opcion: ")
            val opcion = readln().toIntOrNull()

            when (opcion) {
                null -> println("\nLa opcion tiene que ser un numero entero!\n")
                !in 0..6 -> println("\nSelecciona una opcion entre las disponibles\n")
                0 -> {
                    println("\nHasta luego!\n")
                    isRunning = false
                }
                1 -> PecesDAO.listarPeces()
                2 -> PecesDAO.listarPezId()
                3 -> PecesDAO.llevarPecesAlAcuario()
                4 -> PecesDAO.anadirPez()
                5 -> menuModificar()
                6 -> PecesDAO.eliminarPez()
            }
        }
    }

    fun menuModificar() {
        var isRunning = true

        while (isRunning) {
            println("\nMODIFICAR\n")
            println("1. Modificar nombre comun")
            println("2. Modificar nombre cientifico")
            println("3. Modificar stock")
            println("4. Modificar precio")
            println("0. Volver")
            print("\nSelecciona una opcion: ")
            val opcion = readln().toIntOrNull()

            when (opcion) {
                null -> println("\nLa opcion tiene que ser un numero entero!\n")
                !in 0..5 -> println("\nSelecciona una opcion entre las disponibles\n")
                0 -> {
                    println("\nVolviendo ...\n")
                    isRunning = false
                }
                1 -> PecesDAO.modificarNomComun()
                2 -> PecesDAO.modificarNomCient()
                3 -> PecesDAO.modificarStock()
                4 -> PecesDAO.modificarPrecio()
            }
        }
    }
}

object PecesDAO {
    fun listarPeces() {
        conectarBD()?.use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeQuery("SELECT * FROM peces").use { rs ->
                    while (rs.next()) {
                        println("\nID: ${rs.getInt("id")}\nNombre comun: ${rs.getString("nombre_comun")}\n" +
                                "Nombre cientifico: ${rs.getString("nombre_cientifico")}\n" +
                                "Stock: ${rs.getInt("stock")}\nPrecio: ${rs.getInt("precio")}")
                    }
                }
            }
        } ?: println("No se pudo establecer la conexion")
    }

    fun listarPezId() {

        var idPez: Int? = null

        while (idPez == null) {
            print("\nIntroduce el ID del pez que quieras consultar: ")
            val tempId = readln().toIntOrNull()
            if (tempId == null) {
                println("\nEl id tiene que ser un numero entero!\n")
            } else {
                idPez = tempId
            }
        }

        conectarBD()?.use { conn ->
            conn.prepareStatement("SELECT * FROM peces WHERE id = ?").use { pstmt ->
                pstmt.setInt(1, idPez)
                pstmt.executeQuery().use { rs ->
                    if (rs.next()) {
                        println("\n[$idPez] Nombre comun: ${rs.getString("nombre_comun")}, " +
                                "nombre cientifico: ${rs.getString("nombre_cientifico")}, " +
                                "stock: ${rs.getInt("stock")}, precio: ${rs.getInt("precio")}")
                    } else {
                        println("\nEl Id proporcionado no existe!\n")
                    }
                }
            }
        } ?: println("No se pudo establecer la conexion")
    }

    fun anadirPez() {

        var nombreComun = ""
        var nombreCient = ""
        var stock: Int? = null
        var precio: Int? = null

        while (nombreComun.isBlank()) {
            print("Introduce el nombre del nuevo pez: ")
            val tempNomComun = readln()
            if (tempNomComun.isBlank()) {
                println("\nEl nombre no puede estar vacio!\n")
            } else {
                nombreComun = tempNomComun
            }
        }

        while (nombreCient.isBlank()) {
            print("Introduce el nombre cientifico del nuevo pez: ")
            val tempNomCient = readln()
            if (tempNomCient.isBlank()) {
                println("\nEl nombre cientifico no puede estar vacio!\n")
            } else {
                nombreCient = tempNomCient
            }
        }

        while (stock == null) {
            print("Introduce el stock del pez: ")
            val tempStock = readln().toIntOrNull()
            if (tempStock == null) {
                println("\nEl stock tiene que ser un numero entero!\n")
            } else {
                stock = tempStock
            }
        }

        while (precio == null) {
            print("Introduce el precio del pez: ")
            val tempPrecio = readln().toIntOrNull()
            if (tempPrecio == null) {
                println("\nEl precio tiene que ser un numero entero!\n")
            } else {
                precio = tempPrecio
            }
        }

        conectarBD()?.use { conn ->
            conn.prepareStatement(
                "INSERT INTO Criaturas (nombre, id_clase, habitat, color,\n" +
                        "altura) VALUES (?, ?, ?, ?, ?)"
            ).use { pstmt ->
                pstmt.setString(1, nombreComun)
                pstmt.setString(2, nombreCient)
                pstmt.setInt(3, stock)
                pstmt.setInt(4, precio)
                pstmt.executeUpdate()
                println("\nNuevo registro: '$nombreComun' insertado con exito\n")
            }
        } ?: println("No se pudo establecer la conexion")
    }

    fun eliminarPez() {

        var idPez: Int? = null

        while (idPez == null) {
            print("Introduce el ID para eliminar el registro: ")
            val tempId = readln().toIntOrNull()
            if (tempId == null) {
                println("\nEl id ha de ser un numero entero!\n")
            } else {
                idPez = tempId
            }
        }

        conectarBD()?.use { conn ->
            conn.prepareStatement("DELETE FROM peces WHERE id = ?").use { pstmt ->
                pstmt.setInt(1, idPez)
                val filas = pstmt.executeUpdate()
                if (filas > 0) {
                    println("\nRegistro con id $idPez eliminado satisfactoriamente\n")
                } else {
                    println("\nNo se encontro ningun registro con el id $idPez\n")
                }
            }
        } ?: println("No se pudo establecer la conexion")
    }

    fun modificarNomComun() {
        var idPez: Int? = null
        var nuevoNomCom = ""

        while (idPez == null) {
            print("Introduce el id para modificar su nombre: ")
            val tempId = readln().toIntOrNull()
            if (tempId == null) {
                println("\nEl id ha de ser un numero entero!\n")
            } else {
                idPez = tempId
            }
        }

        while (nuevoNomCom.isBlank()) {
            print("Introduce el nuevo nombre: ")
            val tempNomCom = readln()
            if (tempNomCom.isBlank()) {
                println("\nEl nombre no puede estar vacio!\n")
            } else {
                nuevoNomCom = tempNomCom
            }
        }

        conectarBD()?.use { conn ->
            conn.prepareStatement(
                "UPDATE peces SET nombre_comun = ? WHERE id = ?"
            ).use { pstmt ->
                pstmt.setString(1, nuevoNomCom)
                pstmt.setInt(2, idPez)
                val filas = pstmt.executeUpdate()
                if (filas > 0) {
                    println("\nRegistro con id: $idPez actualizado con exito.\n")
                } else {
                    println("\nNo se encontro ningun registro con el id $idPez\n")
                }
            }
        } ?: println("No se pudo establecer la conexion")
    }

    fun modificarNomCient() {
        var idPez: Int? = null
        var nuevoNomCient = ""

        while (idPez == null) {
            print("Introduce el id para modificar su nombre: ")
            val tempId = readln().toIntOrNull()
            if (tempId == null) {
                println("\nEl id ha de ser un numero entero!\n")
            } else {
                idPez = tempId
            }
        }

        while (nuevoNomCient.isBlank()) {
            print("Introduce el nuevo nombre cientifico: ")
            val tempNomCient = readln()
            if (tempNomCient.isBlank()) {
                println("\nEl nombre cientifico no puede estar vacio!\n")
            } else {
                nuevoNomCient = tempNomCient
            }
        }

        conectarBD()?.use { conn ->
            conn.prepareStatement(
                "UPDATE peces SET nombre_cientifico = ? WHERE id = ?"
            ).use { pstmt ->
                pstmt.setString(1, nuevoNomCient)
                pstmt.setInt(2, idPez)
                val filas = pstmt.executeUpdate()
                if (filas > 0) {
                    println("\nRegistro con id: $idPez actualizado con exito.\n")
                } else {
                    println("\nNo se encontro ningun registro con el id $idPez\n")
                }
            }
        } ?: println("No se pudo establecer la conexion")
    }

    fun modificarStock() {
        var idPez: Int? = null
        var nuevoStock: Int? = null

        while (idPez == null) {
            print("Introduce el id para modificar su stock: ")
            val tempId = readln().toIntOrNull()
            if (tempId == null) {
                println("\nEl id ha de ser un numero entero!\n")
            } else {
                idPez = tempId
            }
        }

        while (nuevoStock == null) {
            print("Introduce el nuevo stock: ")
            val tempStock = readln().toIntOrNull()
            if (tempStock == null) {
                println("\nEl stock no puede estar vacio!\n")
            } else {
                nuevoStock = tempStock
            }
        }


        conectarBD()?.use { conn ->
            conn.prepareStatement(
                "UPDATE peces SET stock = ? WHERE id = ?"
            ).use { pstmt ->
                pstmt.setInt(1, nuevoStock)
                pstmt.setInt(2, idPez)
                val filas = pstmt.executeUpdate()
                if (filas > 0) {
                    println("\nRegistro con id: $idPez actualizado con exito.\n")
                } else {
                    println("\nNo se encontro ningun registro con el id $idPez\n")
                }
            }
        } ?: println("No se pudo establecer la conexion")
    }

    fun modificarPrecio() {
        var idPez: Int? = null
        var nuevoPrecio: Int? = null

        while (idPez == null) {
            print("Introduce el id para modificar su precio: ")
            val tempId = readln().toIntOrNull()
            if (tempId == null) {
                println("\nEl id ha de ser un numero entero!\n")
            } else {
                idPez = tempId
            }
        }

        while (nuevoPrecio == null) {
            print("Introduce el nuevo precio: ")
            val tempPrecio = readln().toIntOrNull()
            if (tempPrecio == null) {
                println("\nEl precio no puede estar vacio!\n")
            } else {
                nuevoPrecio = tempPrecio
            }
        }


        conectarBD()?.use { conn ->
            conn.prepareStatement(
                "UPDATE peces SET precio = ? WHERE id = ?"
            ).use { pstmt ->
                pstmt.setInt(1, nuevoPrecio)
                pstmt.setInt(2, idPez)
                val filas = pstmt.executeUpdate()
                if (filas > 0) {
                    println("\nRegistro con id: $idPez actualizado con exito.\n")
                } else {
                    println("\nNo se encontro ningun registro con el id $idPez\n")
                }
            }
        } ?: println("No se pudo establecer la conexion")
    }

    fun llevarPecesAlAcuario() {
        var idPez: Int? = null
        var idAcuario: Int? = null
        var cantidad: Int? = null

        listarPeces()

        while (idPez == null) {
            print("Que pez quieres mover al acuario? [ID]: ")
            val tempId = readln().toIntOrNull()
            if (tempId == null) {
                println("\nEl id ha de ser un numero entero!\n")
            } else {
                idPez = tempId
            }
        }

        while (cantidad == null) {
            print("Cuantos peces quieres mover?: ")
            val tempCantidad = readln().toIntOrNull()
            if (tempCantidad == null) {
                println("\nLa cantidad tiene que ser un numero entero!\n")
            } else {
                cantidad = tempCantidad
            }
        }

        AcuariosDAO.listarAcuarios()

        while (idAcuario == null) {
            print("\nA que acuario lo deseas mover? [ID]: ")
            val tempIdAcuario = readln().toIntOrNull()
            if (tempIdAcuario == null) {
                println("\nEl id ha de ser un numero entero!\n")
            } else {
                idAcuario = tempIdAcuario
            }
        }

        conectarBD()?.use { conn ->
            try {
                conn.autoCommit = false

                // Restar stock de peces
                conn.prepareStatement(
                    "UPDATE peces SET stock = stock - $cantidad WHERE id = ?"
                ).use { stock ->
                    stock.setInt(1, idPez)
                    stock.executeUpdate()
                }

                // Anadir linea en tabla acuarios_peces
                conn.prepareStatement(
                    "INSERT INTO acuarios_peces(id_acuario, id_pez, cantidad) VALUES(?, ?, ?)"
                ).use { mover ->
                    mover.setInt(1, idAcuario)
                    mover.setInt(2, idPez)
                    mover.setInt(3, cantidad)
                    mover.executeUpdate()
                }

                conn.commit()
                println("\nTransaccion realizada con exito!\n")
            } catch (e: SQLException) {
                if (e.message?.contains("UNIQUE constraint failed") == true) {
                    println("Intento de insertar clave duplicada")
                    conn.rollback()
                    println("Transaccion revertida")
                } else {
                    throw e
                }
            } finally {
                println("\nFin del programa\n")
            }
        }
    }
}

object AcuariosDAO {
    fun listarAcuarios() {
        conectarBD()?.use { conn ->
            conn.createStatement().use { stmt ->
                stmt.executeQuery("SELECT * FROM acuarios").use { rs ->
                    while (rs.next()) {
                        println("\nID [${rs.getInt("id_acuario")}] Nombre acuario: ${rs.getString("nombre")}")
                    }
                }
            }
        } ?: println("No se pudo establecer la conexion")
    }
}

fun conectarBD(): Connection? {
    return try {
        DriverManager.getConnection(URL_BD)
    } catch (e: SQLException) {
        e.printStackTrace()
        null
    }
}

fun listarClases(): MutableList<Int> {

    val idsValidos = mutableListOf<Int>()
    conectarBD()?.use { conn ->
        conn.createStatement().use { stmt ->
            stmt.executeQuery("SELECT * from clases").use { rs ->
                while (rs.next()) {
                    val id = rs.getInt("id_clase")
                    println("ID: $id = ${rs.getString("clase")}")
                    idsValidos.add(id)
                }
            }
        }
    } ?: println("No se pudo establecer la conexion")
    return idsValidos
}