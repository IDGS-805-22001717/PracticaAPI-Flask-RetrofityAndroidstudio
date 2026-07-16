from flask import Flask
from flask_cors import CORS

app = Flask(__name__)
CORS(app)  # Permitir peticiones desde cualquier origen

# Base de datos simulada (lista en memoria)
reservations_db = []
counter = 1  # Para IDs autoincrementales

# Modelo de datos
class HotelReservation:
    def __init__(self, nombre_cliente, email, telefono, hotel, habitacion, 
                 fecha_entrada, fecha_salida, numero_huespedes, observaciones=None):
        global counter
        self.id = counter
        counter += 1
        self.nombre_cliente = nombre_cliente
        self.email = email
        self.telefono = telefono
        self.hotel = hotel
        self.habitacion = habitacion
        self.fecha_entrada = fecha_entrada
        self.fecha_salida = fecha_salida
        self.numero_huespedes = numero_huespedes
        self.observaciones = observaciones

    def to_dict(self):
        return {
            "id": self.id,
            "nombre_cliente": self.nombre_cliente,
            "email": self.email,
            "telefono": self.telefono,
            "hotel": self.hotel,
            "habitacion": self.habitacion,
            "fecha_entrada": self.fecha_entrada,
            "fecha_salida": self.fecha_salida,
            "numero_huespedes": self.numero_huespedes,
            "observaciones": self.observaciones
        }

    def update(self, data):
        self.nombre_cliente = data.get('nombre_cliente', self.nombre_cliente)
        self.email = data.get('email', self.email)
        self.telefono = data.get('telefono', self.telefono)
        self.hotel = data.get('hotel', self.hotel)
        self.habitacion = data.get('habitacion', self.habitacion)
        self.fecha_entrada = data.get('fecha_entrada', self.fecha_entrada)
        self.fecha_salida = data.get('fecha_salida', self.fecha_salida)
        self.numero_huespedes = data.get('numero_huespedes', self.numero_huespedes)
        self.observaciones = data.get('observaciones', self.observaciones)