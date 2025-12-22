package functions;

public final class Functions {
	private Functions() {
	}

	public static double integrate(Function f, double left, double right, double step) {
		if (step <= 0)
			throw new IllegalArgumentException("step должно быть > 0");
		if (left < f.getLeftDomainBorder() || right > f.getRightDomainBorder()) {
			throw new IllegalArgumentException(
					"Интегрируемый диапазон находится за пределами области определения функции");
		}
		if (left > right) {
			double tmp = left;
			left = right;
			right = tmp;
		}
		int n = (int) ((right - left) / step);
		double sum = 0.0;
		sum += 0.5 * f.getFunctionValue(left);
		for (int i = 1; i <= n; i++) {
			double x = left + i * step;
			sum += f.getFunctionValue(x);
		}
		double last = left + n * step;
		if (last < right) {
			double acc = 0.5 * f.getFunctionValue(left);
			double pos = left;
			while (pos + step <= right) {
				double nx = pos + step;
				acc += f.getFunctionValue(nx);
				pos = nx;
			}
			if (pos < right) {
				acc += 0.5 * f.getFunctionValue(right);
			} else {
				acc += 0.0;
			}
			double area = 0.0;
			pos = left;
			while (pos < right) {
				double nx = Math.min(pos + step, right);
				double a = f.getFunctionValue(pos);
				double b = f.getFunctionValue(nx);
				area += 0.5 * (a + b) * (nx - pos);
				pos = nx;
			}
			return area;
		}
		double area = 0.0;
		double pos = left;
		while (pos < right) {
			double nx = Math.min(pos + step, right);
			double a = f.getFunctionValue(pos);
			double b = f.getFunctionValue(nx);
			area += 0.5 * (a + b) * (nx - pos);
			pos = nx;
		}
		return area;
	}
}
