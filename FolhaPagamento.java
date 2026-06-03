import java.util.ArrayList;
import java.util.Scanner;

public class FolhaPagamento {

    public static final double SALARIO_BASE = 2000.00;
    public static final double PERCENTUAL_COMISSAO = 5.0;

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ArrayList<Funcionario> funcionarios = new ArrayList<>();

        int opcao;

        do {
            System.out.println("\n===== FOLHA DE PAGAMENTO =====");
            System.out.println("1 - Cadastrar Funcionário Padrão");
            System.out.println("2 - Cadastrar Funcionário Comissionado");
            System.out.println("3 - Cadastrar Funcionário Produção");
            System.out.println("4 - Gerar Folha de Pagamento");
            System.out.println("0 - Sair");
            System.out.print("Escolha uma opção: ");

            opcao = lerInteiro(sc, "Opção inválida. Digite um número.");

            switch (opcao) {
                case 1:
                    cadastrarPadrao(sc, funcionarios);
                    break;

                case 2:
                    cadastrarComissionado(sc, funcionarios);
                    break;

                case 3:
                    cadastrarProducao(sc, funcionarios);
                    break;

                case 4:
                    gerarFolha(funcionarios);
                    break;

                case 0:
                    System.out.println("Programa encerrado.");
                    break;

                default:
                    System.out.println("Opção inválida!");
            }

        } while (opcao != 0);

        sc.close();
    }

    private static void cadastrarPadrao(Scanner sc, ArrayList<Funcionario> funcionarios) {
        String nome = lerNome(sc);
        int matricula = lerMatricula(sc, funcionarios);

        funcionarios.add(new FuncionarioPadrao(matricula, nome));
        System.out.println("Funcionário padrão cadastrado com sucesso!");
    }

    private static void cadastrarComissionado(Scanner sc, ArrayList<Funcionario> funcionarios) {
        String nome = lerNome(sc);
        int matricula = lerMatricula(sc, funcionarios);
        double vendas = lerDoublePositivo(sc, "Valor das vendas: ", "Informe um valor de vendas válido (>= 0).");

        funcionarios.add(new FuncionarioComissionado(matricula, nome, vendas));
        System.out.printf("Comissão aplicada automaticamente: %.0f%%%n", PERCENTUAL_COMISSAO);
        System.out.println("Funcionário comissionado cadastrado com sucesso!");
    }

    private static void cadastrarProducao(Scanner sc, ArrayList<Funcionario> funcionarios) {
        String nome = lerNome(sc);
        int matricula = lerMatricula(sc, funcionarios);
        int quantidade = lerInteiroPositivo(sc, "Quantidade de peças: ", "Informe uma quantidade válida (>= 0).");
        double valorPeca = lerDoublePositivo(sc, "Valor por peça: ", "Informe um valor por peça válido (>= 0).");

        funcionarios.add(new FuncionarioProducao(matricula, nome, quantidade, valorPeca));
        System.out.println("Funcionário de produção cadastrado com sucesso!");
    }

    private static void gerarFolha(ArrayList<Funcionario> funcionarios) {
        System.out.println("\n===== FOLHA DE PAGAMENTO =====");

        if (funcionarios.isEmpty()) {
            System.out.println("Nenhum funcionário cadastrado.");
            return;
        }

        double total = 0;

        for (Funcionario f : funcionarios) {
            double salario = f.calcularSalario();
            total += salario;

            System.out.println("----------------------------");
            System.out.println("Matrícula: " + f.getMatricula());
            System.out.println("Nome: " + f.getNome());
            System.out.println("Tipo: " + f.getTipo());
            System.out.printf("Salário Final: R$ %.2f%n", salario);
        }

        System.out.println("============================");
        System.out.printf("Total da folha: R$ %.2f%n", total);
    }

    private static String lerNome(Scanner sc) {
        while (true) {
            System.out.print("Nome: ");
            String nome = sc.nextLine().trim();

            if (!nome.isEmpty()) {
                return nome;
            }

            System.out.println("O nome não pode ser vazio.");
        }
    }

    private static int lerMatricula(Scanner sc, ArrayList<Funcionario> funcionarios) {
        while (true) {
            int matricula = lerInteiroPositivo(sc, "Matrícula: ", "Informe uma matrícula válida (número inteiro >= 0).");

            if (!matriculaJaCadastrada(funcionarios, matricula)) {
                return matricula;
            }

            System.out.println("Já existe um funcionário com essa matrícula.");
        }
    }

    private static boolean matriculaJaCadastrada(ArrayList<Funcionario> funcionarios, int matricula) {
        for (Funcionario f : funcionarios) {
            if (f.getMatricula() == matricula) {
                return true;
            }
        }
        return false;
    }

    private static int lerInteiro(Scanner sc, String mensagemErro) {
        while (true) {
            if (sc.hasNextInt()) {
                int valor = sc.nextInt();
                sc.nextLine();
                return valor;
            }

            sc.nextLine();
            System.out.println(mensagemErro);
        }
    }

    private static int lerInteiroPositivo(Scanner sc, String prompt, String mensagemErro) {
        while (true) {
            System.out.print(prompt);
            if (sc.hasNextInt()) {
                int valor = sc.nextInt();
                sc.nextLine();

                if (valor >= 0) {
                    return valor;
                }
            } else {
                sc.nextLine();
            }

            System.out.println(mensagemErro);
        }
    }

    private static double lerDoublePositivo(Scanner sc, String prompt, String mensagemErro) {
        while (true) {
            System.out.print(prompt);
            if (sc.hasNextDouble()) {
                double valor = sc.nextDouble();
                sc.nextLine();

                if (valor >= 0) {
                    return valor;
                }
            } else {
                sc.nextLine();
            }

            System.out.println(mensagemErro);
        }
    }

}

abstract class Funcionario {

    protected int matricula;
    protected String nome;

    public Funcionario(int matricula, String nome) {
        this.matricula = matricula;
        this.nome = nome;
    }

    public int getMatricula() {
        return matricula;
    }

    public String getNome() {
        return nome;
    }

    public abstract double calcularSalario();

    public abstract String getTipo();
}

class FuncionarioPadrao extends Funcionario {

    public FuncionarioPadrao(int matricula, String nome) {
        super(matricula, nome);
    }

    @Override
    public double calcularSalario() {
        return FolhaPagamento.SALARIO_BASE;
    }

    @Override
    public String getTipo() {
        return "Padrão";
    }
}

class FuncionarioComissionado extends Funcionario {

    private double vendas;

    public FuncionarioComissionado(int matricula, String nome, double vendas) {
        super(matricula, nome);
        this.vendas = vendas;
    }

    @Override
    public double calcularSalario() {
        double comissao = vendas * FolhaPagamento.PERCENTUAL_COMISSAO / 100;
        return FolhaPagamento.SALARIO_BASE + comissao;
    }

    @Override
    public String getTipo() {
        return "Comissionado";
    }
}

class FuncionarioProducao extends Funcionario {

    private int quantidadeProduzida;
    private double valorPorPeca;

    public FuncionarioProducao(
            int matricula,
            String nome,
            int quantidadeProduzida,
            double valorPorPeca) {

        super(matricula, nome);
        this.quantidadeProduzida = quantidadeProduzida;
        this.valorPorPeca = valorPorPeca;
    }

    @Override
    public double calcularSalario() {
        double bonus = valorPorPeca * quantidadeProduzida;
        return FolhaPagamento.SALARIO_BASE + bonus;
    }

    @Override
    public String getTipo() {
        return "Produção";
    }
}
