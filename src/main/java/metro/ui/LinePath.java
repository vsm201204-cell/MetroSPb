package metro.ui;

import java.awt.geom.Path2D;
import java.awt.geom.Point2D;

/**
 * Ломаная линия метро. Умеет определять положение точки вдоль ломаной
 * и вырезать участок между двумя положениями (для подсветки маршрута).
 */
final class LinePath {
    private final double[] xs;
    private final double[] ys;
    private final double[] cumulative; // длина ломаной от начала до каждой вершины

    /**
     * Создаёт и инициализирует объект LinePath.
     *
     * @param points координаты точек
     */
    LinePath(int[][] points) {
        int n = points.length;
        xs = new double[n];
        ys = new double[n];
        cumulative = new double[n];
        for (int i = 0; i < n; i++) {
            xs[i] = points[i][0];
            ys[i] = points[i][1];
            if (i > 0) {
                cumulative[i] = cumulative[i - 1] + Math.hypot(xs[i] - xs[i - 1], ys[i] - ys[i - 1]);
            }
        }
    }

    /**
     * Вся ломаная целиком.
     *
     * @return результат операции
     */
    Path2D.Double whole() {
        Path2D.Double path = new Path2D.Double();
        path.moveTo(xs[0], ys[0]);
        for (int i = 1; i < xs.length; i++) {
            path.lineTo(xs[i], ys[i]);
        }
        return path;
    }

    /**
     * Расстояние от начала ломаной до проекции точки (x, y) на неё.
     *
     * @param x горизонтальная координата
     * @param y вертикальная координата
     * @return результат операции
     */
    double locate(double x, double y) {
        double bestDistance = Double.MAX_VALUE;
        double bestPosition = 0;
        for (int i = 0; i < xs.length - 1; i++) {
            double dx = xs[i + 1] - xs[i];
            double dy = ys[i + 1] - ys[i];
            double lengthSq = dx * dx + dy * dy;
            double t = ((x - xs[i]) * dx + (y - ys[i]) * dy) / lengthSq;
            t = Math.max(0, Math.min(1, t));
            double distance = Math.hypot(x - (xs[i] + t * dx), y - (ys[i] + t * dy));
            if (distance < bestDistance) {
                bestDistance = distance;
                bestPosition = cumulative[i] + t * Math.sqrt(lengthSq);
            }
        }
        return bestPosition;
    }

    /**
     * Участок ломаной между двумя положениями (порядок аргументов не важен).
     *
     * @param from начальная станция или положение начала участка
     * @param to   конечная станция или положение конца участка
     * @return результат операции
     */
    Path2D.Double between(double from, double to) {
        double a = Math.min(from, to);
        double b = Math.max(from, to);
        Path2D.Double path = new Path2D.Double();
        Point2D start = pointAt(a);
        path.moveTo(start.getX(), start.getY());
        for (int i = 0; i < xs.length; i++) {
            if (cumulative[i] > a && cumulative[i] < b) {
                path.lineTo(xs[i], ys[i]);
            }
        }
        Point2D end = pointAt(b);
        path.lineTo(end.getX(), end.getY());
        return path;
    }

    /**
     * Вычисляет координаты точки по расстоянию вдоль линии.
     *
     * @param position расстояние вдоль линии
     * @return результат операции
     */
    private Point2D pointAt(double position) {
        int last = xs.length - 2;
        for (int i = 0; i <= last; i++) {
            if (position <= cumulative[i + 1] || i == last) {
                double length = cumulative[i + 1] - cumulative[i];
                double t = length == 0 ? 0 : (position - cumulative[i]) / length;
                return new Point2D.Double(
                        xs[i] + t * (xs[i + 1] - xs[i]),
                        ys[i] + t * (ys[i + 1] - ys[i]));
            }
        }
        return new Point2D.Double(xs[0], ys[0]);
    }
}