package me.eldodebug.soar.management.event;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class EventManager {

	private final Map<Class<?>, CopyOnWriteArrayList<Data>> REGISTRY_MAP = new ConcurrentHashMap<Class<?>, CopyOnWriteArrayList<Data>>();

	public void register(Object o) {
		for (Method method : o.getClass().getDeclaredMethods()) {
			if (!isMethodBad(method)) {
				register(method, o);
			}
		}
	}

	public void register(Object o, Class<? extends Event> clazz) {
		for (Method method : o.getClass().getDeclaredMethods()) {
			if (!isMethodBad(method, clazz)) {
				register(method, o);
			}
		}
	}

	@SuppressWarnings("unchecked")
	private synchronized void register(Method method, Object o) {
		Class<?> clazz = method.getParameterTypes()[0];
		final Data methodData = new Data(o, method, method.getAnnotation(EventTarget.class).value());

		if (!methodData.target.isAccessible()) {
			methodData.target.setAccessible(true);
		}

		CopyOnWriteArrayList<Data> list = REGISTRY_MAP.get(clazz);
		if (list != null) {
			if (!list.contains(methodData)) {
				list.add(methodData);
				sortListValue((Class<? extends Event>) clazz);
			}
		} else {
			CopyOnWriteArrayList<Data> newList = new CopyOnWriteArrayList<Data>();
			newList.add(methodData);
			REGISTRY_MAP.put(clazz, newList);
		}
	}

	public synchronized void unregister(final Object o) {
		for (CopyOnWriteArrayList<Data> list : REGISTRY_MAP.values()) {
			list.removeIf(methodData -> methodData.source.equals(o));
		}

		cleanMap(true);
	}

	public synchronized void unregister(final Object o, final Class<? extends Event> clazz) {
		CopyOnWriteArrayList<Data> list = REGISTRY_MAP.get(clazz);
		if (list != null) {
			list.removeIf(methodData -> methodData.source.equals(o));
			cleanMap(true);
		}
	}

	public synchronized void cleanMap(boolean b) {
		if (!b) {
			REGISTRY_MAP.clear();
		} else {
			REGISTRY_MAP.entrySet().removeIf(entry -> entry.getValue().isEmpty());
		}
	}

	public synchronized void removeEnty(Class<? extends Event> clazz) {
		REGISTRY_MAP.remove(clazz);
	}

	private void sortListValue(Class<? extends Event> clazz) {
		CopyOnWriteArrayList<Data> current = REGISTRY_MAP.get(clazz);
		if (current == null) {
			return;
		}

		CopyOnWriteArrayList<Data> sorted = new CopyOnWriteArrayList<Data>();

		for (byte b : Priority.VALUE_ARRAY) {
			for (Data methodData : current) {
				if (methodData.priority == b) {
					sorted.add(methodData);
				}
			}
		}

		REGISTRY_MAP.put(clazz, sorted);
	}

	private boolean isMethodBad(final Method method) {
		return method.getParameterTypes().length != 1 || !method.isAnnotationPresent(EventTarget.class);
	}

	private boolean isMethodBad(Method method, Class<? extends Event> clazz) {
		return isMethodBad(method) || !method.getParameterTypes()[0].equals(clazz);
	}

	public List<Data> get(final Class<? extends Event> clazz) {
		return REGISTRY_MAP.get(clazz);
	}

	public synchronized void shutdown() {
		REGISTRY_MAP.clear();
	}

}
