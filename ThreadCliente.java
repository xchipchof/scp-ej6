import java.util.Random;
import java.util.concurrent.*;
public class ThreadCliente implements Callable<String>
{
    private final int idCliente;
    private final String nombreCliente;
    private final int numOperaciones;

    public final Random GeneradorAleatorios;

    public enum TipoOperaciones { Ingreso, Retirar };

    public ThreadCliente(int idCliente, String nombreCliente, int numOperaciones)
    {
        this.idCliente = idCliente;
        this.nombreCliente = nombreCliente;
        this.numOperaciones = numOperaciones;
        this.GeneradorAleatorios =  new Random(this.idCliente);
    }

    public Random getGenerador() {
        return GeneradorAleatorios;
    }
    public CuentaBancaria getCuentaAleatoria(){ return BancoConcNoSinc.Cuentas.get(GeneradorAleatorios.nextInt(BancoConcNoSinc.Cuentas.size())); }

    @Override
    public String call()
    {
        StringBuilder log = new StringBuilder();
        CuentaBancaria cuenta1, cuenta2;

        try {
            for (int j = 0; j < numOperaciones; j++)
            {
                TipoOperaciones tipo = TipoOperaciones.values()[getGenerador().nextInt(0,TipoOperaciones.values().length)];
                double cantidad = ((getGenerador().nextInt(10)+1)*10); // entre 10 y 100€

                Thread.sleep(getGenerador().nextInt(100)); // pausa aleatoria

                switch (tipo)
                {
                    case TipoOperaciones.Ingreso:
                        cuenta1 = getCuentaAleatoria();
                        cuenta1.ingresar(cantidad, nombreCliente, log);
                        break;

                    case TipoOperaciones.Retirar:
                        cuenta1 = getCuentaAleatoria();
                        cuenta1.retirar(cantidad, nombreCliente, log);
                        break;
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        return log.toString();
    }
}