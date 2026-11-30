package me.eldodebug.soar.management.event;

import java.lang.reflect.Method;
import java.util.Objects;

public class Data {

	public final Object source;
	public final Method target;
	public final byte priority;

	public Data(Object source, Method target, byte priority) {
		this.source = source;
		this.target = target;
		this.priority = priority;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (!(obj instanceof Data)) {
			return false;
		}
		Data other = (Data) obj;
		return Objects.equals(this.source, other.source) && Objects.equals(this.target, other.target);
	}

	@Override
	public int hashCode() {
		return Objects.hash(this.source, this.target);
	}
}
