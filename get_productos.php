<?php
error_reporting(0);

// Configuración de la base de datos
$servername = "localhost";
$username = "root";
$password = ""; // La variable AHORA SÍ está definida, aunque esté vacía.
$dbname = "actividad3";

// Crear conexión
$conn = new mysqli($servername, $username, $password, $dbname);

// Comprobar conexión (esto no se enviará si todo va bien)
if ($conn->connect_error) {
    die("Connection failed: " . $conn->connect_error);
}

// Consulta para obtener todos los productos
$sql = "SELECT id, nombre, precio, coordX, coordY FROM productos";
$result = $conn->query($sql);

$productos = array();

if ($result->num_rows > 0) {
    while($row = $result->fetch_assoc()) {
        $productos[] = $row;
    }
}

$conn->close();

// Devolver el JSON limpio
header('Content-Type: application/json');
echo json_encode($productos);
?>