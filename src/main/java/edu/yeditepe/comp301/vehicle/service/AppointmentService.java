package edu.yeditepe.comp301.vehicle.service;

import edu.yeditepe.comp301.vehicle.client.PartsInventoryClient;
import edu.yeditepe.comp301.vehicle.entity.ServiceAppointment;
import edu.yeditepe.comp301.vehicle.repository.CustomerRepository;
import edu.yeditepe.comp301.vehicle.repository.ServiceAppointmentRepository;
import edu.yeditepe.comp301.vehicle.repository.VehicleRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

import edu.yeditepe.comp301.vehicle.dto.AppointmentRequest;
import edu.yeditepe.comp301.vehicle.entity.Customer;
import edu.yeditepe.comp301.vehicle.entity.Vehicle;
import edu.yeditepe.comp301.vehicle.entity.AppointmentItem;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashMap;
import java.util.Map;

@Service
public class AppointmentService {
    private final CustomerRepository customers;
    private final VehicleRepository vehicles;
    private final ServiceAppointmentRepository appointments;
    private final PartsInventoryClient inventory;

    public AppointmentService(CustomerRepository c, VehicleRepository v, ServiceAppointmentRepository a, PartsInventoryClient i) {
        customers = c;
        vehicles = v;
        appointments = a;
        inventory = i;
    } // TODO: create/retrieve appointment, validate customer/vehicle ownership, check every part remotely, calculate server-side totals and persist only if all stock checks pass.

    @Transactional
    public ServiceAppointment createAppointment(AppointmentRequest r) {

        Customer c = customers.findById(r.customerId())
                .orElseThrow();

        Vehicle v = vehicles.findById(r.vehicleId())
                .orElseThrow();

        if (!v.getCustomer().getId().equals(c.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Vehicle does not belong to customer");
        }

        ServiceAppointment appointment =
                new ServiceAppointment(
                        r.appointmentDate(),
                        "PENDING",
                        c,
                        v
                );

        BigDecimal total = BigDecimal.ZERO;

        Map<Long, Integer> quantities = new HashMap<>();

        for (AppointmentRequest.ItemRequest item : r.items()) {

            if (item.partId() == null || item.partId() <= 0
                    || item.quantity() == null || item.quantity() <= 0) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid part ID or quantity");
            }

            int requestedQuantity = quantities.getOrDefault(
                    item.partId(), 0) + item.quantity();

            quantities.put(item.partId(), requestedQuantity);

            var part = inventory.getPart(item.partId());

            var availability = inventory.checkAvailability(
                    item.partId(), requestedQuantity);

            if (!availability.available()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Insufficient stock");
            }

            BigDecimal unitPrice = part.unitPrice();

            BigDecimal subtotal = unitPrice.multiply(
                    BigDecimal.valueOf(item.quantity()));

            total = total.add(subtotal);

            AppointmentItem appointmentItem =
                    new AppointmentItem(
                            item.description(),
                            item.partId(),
                            item.quantity(),
                            unitPrice
                    );

            appointment.addItem(appointmentItem);
        }

        appointment.setEstimatedTotal(total);

        return appointments.save(appointment);
    }
    public List<ServiceAppointment> byCustomer(Long id){
        return appointments.findByCustomerIdJpql(id);}
    public List<ServiceAppointment> byVehicle(Long id){
        return appointments.findByVehicleOrdered(id);}
    public BigDecimal totalForCustomer(Long id){
        return appointments.totalByCustomer(id);}

    public ServiceAppointment getAppointment(Long id) {
        return appointments.findById(id).orElseThrow();
    }



}