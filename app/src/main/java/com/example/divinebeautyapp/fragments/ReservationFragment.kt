package com.example.divinebeautyapp.fragments

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.divinebeautyapp.R
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Calendar

class ReservationFragment : Fragment() {

    private lateinit var spinnerEstilistas: Spinner
    private lateinit var btnFecha: Button
    private lateinit var btnHora: Button
    private lateinit var btnConfirmar: Button

    private var fechaSeleccionada = ""
    private var horaSeleccionada = ""

    private val db = FirebaseFirestore.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val view = inflater.inflate(R.layout.fragment_reservation, container, false)

        spinnerEstilistas = view.findViewById(R.id.spinnerEstilistas)
        btnFecha = view.findViewById(R.id.btnFecha)
        btnHora = view.findViewById(R.id.btnHora)
        btnConfirmar = view.findViewById(R.id.btnConfirmarReserva)

        cargarEstilistasDisponibles()
        configurarFecha()
        configurarHora()
        confirmarReserva()

        return view
    }

    // ----------------------------------------------------
    // 1. CARGAR ESTILISTAS
    // ----------------------------------------------------
    private fun cargarEstilistasDisponibles() {
        db.collection("stylists")
            .get()
            .addOnSuccessListener { result ->
                val lista = mutableListOf<String>()

                for (doc in result) {
                    val nombre = doc.getString("name")
                    if (!nombre.isNullOrEmpty()) lista.add(nombre)
                }

                if (lista.isEmpty()) lista.add("No hay estilistas")

                val adapter = ArrayAdapter(
                    requireContext(),
                    android.R.layout.simple_spinner_item,
                    lista
                )

                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spinnerEstilistas.adapter = adapter
            }
    }

    // ----------------------------------------------------
    // 2. SELECCIONAR FECHA
    // ----------------------------------------------------
    private fun configurarFecha() {
        btnFecha.setOnClickListener {
            val c = Calendar.getInstance()
            val año = c.get(Calendar.YEAR)
            val mes = c.get(Calendar.MONTH)
            val día = c.get(Calendar.DAY_OF_MONTH)

            val dp = DatePickerDialog(requireContext(),
                { _, y, m, d ->
                    fechaSeleccionada = "$y-${m + 1}-$d"
                    btnFecha.text = fechaSeleccionada
                },
                año, mes, día
            )

            dp.show()
        }
    }

    // ----------------------------------------------------
    // 3. SELECCIONAR HORA
    // ----------------------------------------------------
    private fun configurarHora() {
        btnHora.setOnClickListener {
            val c = Calendar.getInstance()
            val h = c.get(Calendar.HOUR_OF_DAY)
            val min = c.get(Calendar.MINUTE)

            val tp = TimePickerDialog(requireContext(),
                { _, hour, minute ->
                    horaSeleccionada = String.format("%02d:%02d", hour, minute)
                    btnHora.text = horaSeleccionada
                },
                h, min, true
            )

            tp.show()
        }
    }

    // ----------------------------------------------------
    // 4. CONFIRMAR RESERVA
    // ----------------------------------------------------
    private fun confirmarReserva() {
        btnConfirmar.setOnClickListener {

            val estilista = spinnerEstilistas.selectedItem.toString()
            if (fechaSeleccionada.isEmpty() || horaSeleccionada.isEmpty()) {
                Toast.makeText(requireContext(), "Selecciona fecha y hora", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            validarDisponibilidad(estilista)
        }
    }

    // ----------------------------------------------------
    // 5. VALIDAR DISPONIBILIDAD en Firestore
    // ----------------------------------------------------
    private fun validarDisponibilidad(estilista: String) {

        db.collection("reservations")
            .whereEqualTo("estilista", estilista)
            .whereEqualTo("fecha", fechaSeleccionada)
            .whereEqualTo("hora", horaSeleccionada)
            .get()
            .addOnSuccessListener { result ->

                if (!result.isEmpty) {
                    Toast.makeText(
                        requireContext(),
                        "El estilista ya tiene una reserva en esa hora",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    guardarReserva(estilista)
                }
            }
    }

    // ----------------------------------------------------
    // 6. GUARDAR LA RESERVA
    // ----------------------------------------------------
    private fun guardarReserva(estilista: String) {
        val data = hashMapOf(
            "estilista" to estilista,
            "fecha" to fechaSeleccionada,
            "hora" to horaSeleccionada,
            "timestamp" to System.currentTimeMillis()
        )

        db.collection("reservations")
            .add(data)
            .addOnSuccessListener {
                Toast.makeText(requireContext(), "Reserva registrada", Toast.LENGTH_LONG).show()
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Error al guardar", Toast.LENGTH_SHORT).show()
            }
    }

}
