package TeamProject;

/** 
 * Small helper class holding a point with decimal coordinates (As {@code Point} only holds integers).
 * 
 * @author Nathan Phillips
 * @author Joshua Laxman
 */
public class DoublePoint {
	public double x, y;
	public DoublePoint(double x, double y) {
		this.x = x;
		this.y = y;
	}
	
	public DoublePoint(Point point) {
		this((double)(point.x()), (double)(point.y()));
	}
	
	public DoublePoint(double both) {
		this(both, both);
	}
	
	public DoublePoint add(DoublePoint other) {
		return new DoublePoint(this.x + other.x, this.y + other.y);
	}
	
	public DoublePoint subtract(DoublePoint other) {
		return new DoublePoint(this.x - other.x, this.y - other.y);
	}
	
	public DoublePoint multiply(DoublePoint other) {
		return new DoublePoint(this.x * other.x, this.y * other.y);
	}
	
	public DoublePoint divide(DoublePoint other) {
		return new DoublePoint(this.x / other.x, this.y / other.y);
	}
	
	public DoublePoint abs() {
		return new DoublePoint(Math.abs(this.x), Math.abs(this.y));
	}

	@Override
	public String toString() {
		return String.format("%f, %f", this.x, this.y);
	}
}