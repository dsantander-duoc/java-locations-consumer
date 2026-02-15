package cl.duoc.location_consumer.service;

import java.io.IOException;

import org.springframework.amqp.core.Message;

import com.rabbitmq.client.Channel;

import cl.duoc.location_consumer.dto.LocationUpdateDTO;

public interface MensajeService {

	void recibirDeadLetter(Object mensaje);

	void recibirMensajeConAckManual(LocationUpdateDTO dto, Message mensaje, Channel canal) throws IOException;
}
