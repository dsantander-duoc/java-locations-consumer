package cl.duoc.location_consumer.service;

public interface RabbitListenerControlService {

	void pausarListener(String id);

	void reanudarListener(String id);

	boolean isListenerRunning(String id);
}
