import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.*;

public class BancoConcNoSinc
{
    public static List<ThreadCliente> Clientes = new ArrayList<>();
    public static List<Future<String>> Resultados = new ArrayList<>();
    public static List<CuentaBancaria> Cuentas = new ArrayList<>();

    public static ExecutorService PoolHilos = Executors.newCachedThreadPool();
    public static ExecutorService PoolHilosSecuencial = Executors.newFixedThreadPool(1);

    public static int NumCuentas = 1;
    public static int NumClientes = 100;

    // Sincro máximo operaciones concurrentes
    public static final int DMaxOperacionesConcurrentes = 20;
    public static final int DSemilla = 7;
    public static final Random GeneradorAleatorios = new Random(DSemilla);
    public static final int DNumOperaciones = 1;
    public enum ImplementationType { SEQUENTIAL, CONCURRENT_NOSYNCRO, CONCURRENT_SYNCRO }
    public static ImplementationType Tipo = ImplementationType.SEQUENTIAL;

    public static Random getGenerador() {
        return GeneradorAleatorios;
    }

    public static Boolean doSynchro() {
        return Tipo== ImplementationType.CONCURRENT_NOSYNCRO? false:true;
    }

    public static void crearCuentas(int numCuentas)
    {
        for (int i = 0; i < numCuentas; i++) {
            Cuentas.add(new CuentaBancaria(i + 1, getGenerador().nextInt(10)*100)); // saldo inicial entre 100€ y 1000€
        }
    }

    public static void main(String[] args) throws InterruptedException, ExecutionException 
    {
        if (args.length > 3) {
            System.out.println("Uso: java BancoConcSinc [<num_clientes>] [<num_cuentas>] [<tipo_implementacion]");
            return;
        }

        if (args.length>0)
            NumClientes = Integer.parseInt(args[0]);
        if (args.length>1)
            NumCuentas = Integer.parseInt(args[1]);
        if (args.length>2)
            Tipo = ImplementationType.values()[Integer.parseInt(args[2])];

        // Crear cuentas
        crearCuentas(NumCuentas);

        // Crear clientes del banco
        for (int i = 0; i < NumClientes; i++) {
            String nombreCliente = "Cliente" + (i + 1);
            ThreadCliente cliente = new ThreadCliente(i+1, nombreCliente, DNumOperaciones);
            Clientes.add(cliente);
        }

        // Ejecutar Clientes del banco
        long inicio = System.currentTimeMillis();

        if (Tipo==ImplementationType.SEQUENTIAL) {
            Resultados.addAll(PoolHilosSecuencial.invokeAll(Clientes));
            // Esperar fin Clientes.
            PoolHilosSecuencial.awaitTermination(2, TimeUnit.SECONDS);
            PoolHilosSecuencial.shutdown();
        }
        else
        {
            // Lanzar ejecución clientes
            for (ThreadCliente cliente : Clientes)
                Resultados.add(PoolHilos.submit(cliente));
            // Esperar fin Clientes.
            if (doSynchro()) {
                PoolHilos.shutdown();
            }
            else {
                PoolHilos.awaitTermination(2, TimeUnit.SECONDS);
                PoolHilos.shutdown();
            }
        }

        // Mostrar resultados
        long fin = System.currentTimeMillis();
        ImprimirResultados();
        System.out.println("\nTiempo total de ejecución: " + (fin - inicio) + " ms");
    }

    public static void ImprimirResultados() throws ExecutionException, InterruptedException {
        // Mostrar resultados
        System.out.println("\n--- Resumen de operaciones ---");
        for (Future<String> f : Resultados) {
            System.out.print(f.get());
        }

        // Mostrar Estado Cuentas
        System.out.println("\n--- Resumen de operaciones ---");
        for (CuentaBancaria f : Cuentas) {
            System.out.print(f);
        }
    }
}
