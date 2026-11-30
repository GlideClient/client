package me.eldodebug.soar.management.mods.impl;

import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicInteger;

import me.eldodebug.soar.management.language.TranslateText;
import me.eldodebug.soar.management.mods.Mod;
import me.eldodebug.soar.management.mods.ModCategory;
import me.eldodebug.soar.management.nanovg.font.Icons;
import net.java.games.input.Controller;
import net.java.games.input.ControllerEnvironment;
import net.java.games.input.Mouse;

public class RawInputMod extends Mod {

	private static RawInputMod instance;

	private final ArrayList<Mouse> mouseList = new ArrayList<Mouse>();
	private MouseThread thread;

	private boolean initialised;
	private volatile boolean available;
	private final AtomicInteger dx = new AtomicInteger();
	private final AtomicInteger dy = new AtomicInteger();
	private volatile boolean running;

	public RawInputMod() {
		super(Icons.CONTROL_BUTTON_24, TranslateText.RAW_INPUT, TranslateText.RAW_INPUT_DESCRIPTION, ModCategory.OTHER, "", false);

		instance = this;
	}

	@Override
	public void onEnable() {
		super.onEnable();

		stopThread();

		if(!initialised) {

			initialised = true;
			available = true;

			try {
				ControllerEnvironment env = ControllerEnvironment.getDefaultEnvironment();

				if (env.isSupported()) {
					for (Controller controller : env.getControllers()) {
						if(controller instanceof Mouse) {
							mouseList.add((Mouse) controller);
						}
					}
				}else {
					available = false;
				}
			} catch(Exception e) {
				available = false;
			}
		}

		available = !mouseList.isEmpty();
		if(available) {
			running = true;
			thread = new MouseThread();
			thread.setName("Glide-RawInput");
			thread.setDaemon(true);
			thread.start();
		}
	}

	@Override
	public void onDisable() {
		super.onDisable();
		stopThread();
	}

	private void stopThread() {
		running = false;
		if(thread != null) {
			thread.interrupt();
			try {
				thread.join(50);
			} catch (InterruptedException ignored) {}
			thread = null;
		}
		dx.set(0);
		dy.set(0);
	}

	public static RawInputMod getInstance() {
		return instance;
	}

	public MouseThread getThread() {
		return thread;
	}

	public float getDx() {
		return dx.get();
	}

	public float getDy() {
		return dy.get();
	}

	public int consumeDx() {
		return dx.getAndSet(0);
	}

	public int consumeDy() {
		return dy.getAndSet(0);
	}

	public boolean isAvailable() {
		return available;
	}

	public class MouseThread extends Thread {

		@Override
		public void run() {
			while(running) {

				available = !mouseList.isEmpty();

				for (Mouse mouse : mouseList) {

					if (!mouse.poll()) {
						continue;
					}

					int pollDx = (int) mouse.getX().getPollData();
					int pollDy = (int) mouse.getY().getPollData();

					if (org.lwjgl.input.Mouse.isGrabbed()) {
						if (pollDx != 0) {
							dx.addAndGet(pollDx);
						}
						if (pollDy != 0) {
							dy.addAndGet(pollDy);
						}
					}
				}

				try {
					Thread.sleep(1);
				} catch (InterruptedException e) {
					break;
				}
			}
		}

		public void reset() {
			dx.set(0);
			dy.set(0);
		}
	}
}
