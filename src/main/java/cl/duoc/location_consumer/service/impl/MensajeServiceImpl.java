package cl.duoc.location_consumer.service.impl;

import java.io.IOException;
import java.time.LocalDateTime;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rabbitmq.client.Channel;

import cl.duoc.location_consumer.config.RabbitMQConfig;
import cl.duoc.location_consumer.dto.LocationUpdateDTO;
import cl.duoc.location_consumer.model.Bus;
import cl.duoc.location_consumer.model.CurrentLocation;
import cl.duoc.location_consumer.model.LocationHistory;
import cl.duoc.location_consumer.repository.BusRepository;
import cl.duoc.location_consumer.repository.CurrentLocationRepository;
import cl.duoc.location_consumer.repository.LocationHistoryRepository;
import cl.duoc.location_consumer.service.MensajeService;
import jakarta.transaction.Transactional;

@Service
public class MensajeServiceImpl implements MensajeService {
	@Autowired
	private CurrentLocationRepository currentRepo;

	@Autowired
	private LocationHistoryRepository historyRepo;

	@Autowired
	private BusRepository busRepo;

	public MensajeServiceImpl() {
	}

	@RabbitListener(id = "listener-dlx-location-queue", queues = RabbitMQConfig.DLX_QUEUE)
	@Override
	public void recibirDeadLetter(Object objeto) {

		System.out.println("Mensaje recibido en DLQ: " + objeto);
	}

	@RabbitListener(id = "listener-locationQueue", queues = RabbitMQConfig.MAIN_QUEUE, ackMode = "MANUAL")
	@Override
	@Transactional
	public void recibirMensajeConAckManual(LocationUpdateDTO dto, Message mensaje, Channel canal) throws IOException {
		long deliveryTag = mensaje.getMessageProperties().getDeliveryTag();

		try {
			System.out.println("Mensaje recibido: " + new String(mensaje.getBody()));
			// 1. Buscamos el bus (aquí la entidad queda "attached" al contexto de
			// persistencia)
			Bus bus = busRepo.findById(dto.getBusId())
					.orElseThrow(() -> new RuntimeException("Bus not found: " + dto.getBusId()));

			System.out.println("Bus encontrado: " + bus);

			CurrentLocation current = currentRepo.findById(dto.getBusId())
					.orElseGet(() -> {
						CurrentLocation newLoc = new CurrentLocation();
						newLoc.setBus(bus); // Importante: MapsId usará el ID de este bus
						return newLoc;
					});

			// Seteamos los datos actualizados
			current.setBus(bus); // Sincronización explícita para Hibernate
			current.setLatitude(dto.getCurrentLat());
			current.setLongitude(dto.getCurrentLon());
			current.setSpeed(dto.getSpeed());
			current.setHeading(dto.getHeading());

			System.out.println("CurrentLocation actualizado: " + current);
			currentRepo.saveAndFlush(current);

			// 3. Historial
			LocationHistory history = new LocationHistory();
			history.setBus(bus); // Usamos la instancia que trajimos del repo
			history.setLatitude(dto.getCurrentLat());
			history.setLongitude(dto.getCurrentLon());

			historyRepo.save(history);

			canal.basicAck(deliveryTag, false);
			System.out.println("Acknowledge OK enviado");
		} catch (Exception e) {
			System.out.println("Error al procesar el mensaje: " + e.getMessage());
			canal.basicNack(mensaje.getMessageProperties().getDeliveryTag(), false, false);
			System.out.println("Acknowledge NO OK enviado");
		}
	}
}
