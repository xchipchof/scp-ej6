import java.util.Random;

class CuentaBancaria
{
    private final int IdCuenta;
    private double Saldo;

    public Random getGenerador() {
        return BancoConcNoSinc.getGenerador();
    }
    public CuentaBancaria(int idCuenta, double saldoInicial) {
        this.IdCuenta = idCuenta;
        this.Saldo = saldoInicial;
    }

    public void ingresar(double cantidad, String cliente, StringBuilder log)
    {
        Saldo += cantidad;
        String mensaje = cliente + " ingresó " + cantidad + "€ en cuenta " + IdCuenta +
                         " - Saldo actual: " + Saldo;
        System.out.println(mensaje);
        log.append(mensaje).append("\n");
    }

    public void retirar(double cantidad, String cliente, StringBuilder log)
    {
        if (Saldo < cantidad) {
            String mensaje = cliente + " quiere retirar " + cantidad + "€ de cuenta " + IdCuenta +
                             " pero saldo es " + Saldo + "€. Esperando...";
            System.out.println(mensaje); System.out.flush();
            log.append(mensaje).append("\n");

            try {
                // Esperamos a que se ingrese algo de dinero
                Thread.sleep(100);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        Saldo -= cantidad;
        String mensaje = cliente + " retiró " + cantidad + "€ de cuenta " + IdCuenta +
                         " - Saldo actual: " + Saldo;
        System.out.println(mensaje);
        log.append(mensaje).append("\n");
    }

    @Override
    public String toString() {
        return "CuentaBancaria {" +
                "IdCuenta=" + IdCuenta +
                ", Saldo=" + Saldo +
                "}\n";
    }
}
