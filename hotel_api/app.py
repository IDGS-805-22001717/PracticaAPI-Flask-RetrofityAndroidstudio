from flask import Flask, request, jsonify
from models import app, reservations_db, HotelReservation
from flask_cors import CORS

app = Flask(__name__)
CORS(app, supports_credentials=True)

# ==================== RUTAS DE LA API ====================

# GET - Obtener todas las reservaciones
@app.route('/reservaciones', methods=['GET'])
def get_reservations():
    """Retorna todas las reservaciones en formato JSON"""
    result = [res.to_dict() for res in reservations_db]
    return jsonify(result), 200


# GET - Obtener una reservación por ID
@app.route('/reservaciones/<int:id>', methods=['GET'])
def get_reservation(id):
    """Retorna una reservación específica por ID"""
    reservation = next((r for r in reservations_db if r.id == id), None)
    if reservation:
        return jsonify(reservation.to_dict()), 200
    return jsonify({"error": "Reservación no encontrada"}), 404


# POST - Crear una nueva reservación
@app.route('/reservaciones', methods=['POST'])
def create_reservation():
    """Crea una nueva reservación"""
    data = request.get_json()
    
    # Validar campos obligatorios
    required_fields = ['nombre_cliente', 'email', 'telefono', 'hotel', 
                      'habitacion', 'fecha_entrada', 'fecha_salida', 'numero_huespedes']
    
    for field in required_fields:
        if field not in data or not data[field]:
            return jsonify({"error": f"El campo {field} es obligatorio"}), 400
    
    # Crear la reservación
    reservation = HotelReservation(
        nombre_cliente=data['nombre_cliente'],
        email=data['email'],
        telefono=data['telefono'],
        hotel=data['hotel'],
        habitacion=data['habitacion'],
        fecha_entrada=data['fecha_entrada'],
        fecha_salida=data['fecha_salida'],
        numero_huespedes=data['numero_huespedes'],
        observaciones=data.get('observaciones')
    )
    
    reservations_db.append(reservation)
    return jsonify(reservation.to_dict()), 201


# PUT - Actualizar una reservación existente
@app.route('/reservaciones/<int:id>', methods=['PUT'])
def update_reservation(id):
    """Actualiza una reservación existente"""
    reservation = next((r for r in reservations_db if r.id == id), None)
    if not reservation:
        return jsonify({"error": "Reservación no encontrada"}), 404
    
    data = request.get_json()
    reservation.update(data)
    return jsonify(reservation.to_dict()), 200


# DELETE - Eliminar una reservación
@app.route('/reservaciones/<int:id>', methods=['DELETE'])
def delete_reservation(id):
    """Elimina una reservación existente"""
    global reservations_db
    reservation = next((r for r in reservations_db if r.id == id), None)
    if not reservation:
        return jsonify({"error": "Reservación no encontrada"}), 404
    
    reservations_db = [r for r in reservations_db if r.id != id]
    return jsonify({"message": "Reservación eliminada exitosamente"}), 200


# ==================== DATOS DE EJEMPLO ====================

# Agregar algunas reservaciones de ejemplo
def seed_data():
    if len(reservations_db) == 0:
        sample1 = HotelReservation(
            nombre_cliente="Juan Pérez",
            email="juan@ejemplo.com",
            telefono="555-1234",
            hotel="Hotel Marriott",
            habitacion="Suite",
            fecha_entrada="2026-07-20",
            fecha_salida="2026-07-25",
            numero_huespedes=2,
            observaciones="Vista al mar"
        )
        reservations_db.append(sample1)
        
        sample2 = HotelReservation(
            nombre_cliente="María García",
            email="maria@ejemplo.com",
            telefono="555-5678",
            hotel="Hilton",
            habitacion="Doble",
            fecha_entrada="2026-07-22",
            fecha_salida="2026-07-28",
            numero_huespedes=4,
            observaciones="Habitaciones contiguas"
        )
        reservations_db.append(sample2)

seed_data()


# ==================== INICIAR EL SERVIDOR ====================

if __name__ == '__main__':
    print("\n" + "="*50)
    print("🏨 API de Reservaciones de Hotel")
    print("="*50)
    print(f"📊 Reservaciones de ejemplo: {len(reservations_db)}")
    print("\n📌 Endpoints disponibles:")
    print("  GET    /reservaciones        - Obtener todas")
    print("  GET    /reservaciones/<id>   - Obtener una")
    print("  POST   /reservaciones        - Crear nueva")
    print("  PUT    /reservaciones/<id>   - Actualizar")
    print("  DELETE /reservaciones/<id>   - Eliminar")
    print("\n🚀 Servidor corriendo en: http://localhost:5000")
    print("="*50 + "\n")
    
    app.run(debug=True, host='0.0.0.0', port=5000)