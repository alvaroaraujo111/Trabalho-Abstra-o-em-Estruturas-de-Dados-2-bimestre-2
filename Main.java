import java.util.*;

class Pessoa implements Comparable<Pessoa> {
    String nome;
    int idade;

    Pessoa(String nome, int idade){
        this.nome = nome;
        this.idade = idade;
    }

    @Override
    public int compareTo(Pessoa o){
        return this.nome.compareToIgnoreCase(o.nome);
    }

    @Override
    public String toString(){
        return nome + " (" + idade + " anos)";
    }
}

class No<T> {
    T dado;
    No<T> esq, dir;
    No(T d){ this.dado = d; }
}

class ArvoreBinaria<T extends Comparable<T>> {
    No<T> raiz;

    // -------- INSERÇÃO ------------
    void inserir(T v){ raiz = inserir(raiz, v); }
    No<T> inserir(No<T> n, T v){
        if (n == null) return new No<>(v);
        int cmp = v.compareTo(n.dado);
        if (cmp < 0) n.esq = inserir(n.esq, v);
        else if (cmp > 0) n.dir = inserir(n.dir, v);
        return n;
    }

    // -------- BUSCA (BOOLEANA) --------
    boolean buscar(T v){ return buscar(raiz, v); }
    boolean buscar(No<T> n, T v){
        if (n == null) return false;
        int cmp = v.compareTo(n.dado);
        if (cmp == 0) return true;
        return (cmp < 0) ? buscar(n.esq, v) : buscar(n.dir, v);
    }

    // ------- BUSCAR NÓ -----------
    No<T> buscarNo(T v){ return buscarNo(raiz, v); }
    No<T> buscarNo(No<T> n, T v){
        if (n == null) return null;
        int cmp = v.compareTo(n.dado);
        if (cmp == 0) return n;
        return (cmp < 0) ? buscarNo(n.esq, v) : buscarNo(n.dir, v);
    }

    // -------- REMOÇÃO ------------
    void remover(T v){ raiz = remover(raiz, v); }
    No<T> remover(No<T> n, T v){
        if (n == null) return null;

        int cmp = v.compareTo(n.dado);
        if (cmp < 0) n.esq = remover(n.esq, v);
        else if (cmp > 0) n.dir = remover(n.dir, v);
        else { // achou
            if (n.esq == null) return n.dir;
            if (n.dir == null) return n.esq;
            n.dado = menor(n.dir);
            n.dir = remover(n.dir, n.dado);
        }
        return n;
    }

    T menor(No<T> n){
        return (n.esq == null) ? n.dado : menor(n.esq);
    }

    // -------- PERCURSOS ----------
    void pre(){ pre(raiz); System.out.println(); }
    void pre(No<T> n){ if (n!=null){ System.out.print(n.dado+" "); pre(n.esq); pre(n.dir); } }

    void em(){ em(raiz); System.out.println(); }
    void em(No<T> n){ if (n!=null){ em(n.esq); System.out.print(n.dado+" "); em(n.dir); } }

    void pos(){ pos(raiz); System.out.println(); }
    void pos(No<T> n){ if (n!=null){ pos(n.esq); pos(n.dir); System.out.print(n.dado+" "); } }

    // -------- ALTURA -------------
    int altura(){ return altura(raiz); }
    int altura(No<T> n){
        return (n==null)? -1 : 1 + Math.max(altura(n.esq), altura(n.dir));
    }

    // -------- PROFUNDIDADE -------
    int profundidade(T v){ return profundidade(raiz, v, 0); }
    int profundidade(No<T> n, T v, int d){
        if (n == null) return -1;
        int cmp = v.compareTo(n.dado);
        if (cmp == 0) return d;
        return (cmp < 0) ? profundidade(n.esq, v, d+1)
                         : profundidade(n.dir, v, d+1);
    }

    // -------- CAMINHO ATE O NÓ ----
    boolean caminhoAte(No<T> n, T v, List<T> lista){
        if (n == null) return false;
        lista.add(n.dado);
        int cmp = v.compareTo(n.dado);
        if (cmp == 0) return true;
        if (cmp < 0 && caminhoAte(n.esq, v, lista)) return true;
        if (cmp > 0 && caminhoAte(n.dir, v, lista)) return true;
        lista.remove(lista.size()-1);
        return false;
    }

    // -------- ANCESTRAL COMUM ----
    No<T> ancestral(No<T> n, T a, T b){
        if (n == null) return null;
        int ca = a.compareTo(n.dado);
        int cb = b.compareTo(n.dado);
        if (ca < 0 && cb < 0) return ancestral(n.esq, a, b);
        if (ca > 0 && cb > 0) return ancestral(n.dir, a, b);
        return n;
    }

    // -------- CAMINHO ENTRE A -> B ----
    void caminhoEntre(T a, T b){
        List<T> ca = new ArrayList<>();
        List<T> cb = new ArrayList<>();

        if (!caminhoAte(raiz, a, ca) || !caminhoAte(raiz, b, cb)){
            System.out.println("Um dos nós não está na árvore.");
            return;
        }

        No<T> anc = ancestral(raiz, a, b);
        if (anc == null){
            System.out.println("Ancestral não encontrado.");
            return;
        }

        int ia = ca.indexOf(anc.dado);
        int ib = cb.indexOf(anc.dado);

        System.out.print("Caminho: ");

        for (int i = ca.size()-1; i > ia; i--)
            System.out.print(ca.get(i) + " -> ");

        for (int i = ib; i < cb.size(); i++){
            System.out.print(cb.get(i));
            if (i < cb.size()-1) System.out.print(" -> ");
        }
        System.out.println();
    }
}

public class Main {
    public static void main(String[] args){
        Scanner sc = new Scanner(System.in);
        ArvoreBinaria<Pessoa> arv = new ArvoreBinaria<>();

        int op;
        do {
            System.out.println("\n=== MENU ÁRVORE BINÁRIA ===");
            System.out.println("1 - Inserir pessoa");
            System.out.println("2 - Buscar pessoa");
            System.out.println("3 - Remover pessoa");
            System.out.println("4 - Percurso pré-ordem");
            System.out.println("5 - Percurso em ordem");
            System.out.println("6 - Percurso pós-ordem");
            System.out.println("7 - Altura da árvore");
            System.out.println("8 - Profundidade de um nó");
            System.out.println("9 - Caminho entre dois nós");
            System.out.println("0 - Sair");
            System.out.print("Opção: ");
            op = sc.nextInt(); sc.nextLine();

            switch(op){
                case 1:
                    System.out.print("Nome: ");
                    String n = sc.nextLine();
                    System.out.print("Idade: ");
                    int i = sc.nextInt();
                    arv.inserir(new Pessoa(n,i));
                    break;

                case 2:
                    System.out.print("Nome para buscar: ");
                    String b = sc.nextLine();
                    System.out.println(arv.buscar(new Pessoa(b,0)) ? "Encontrado!" : "Não encontrado.");
                    break;

                case 3:
                    System.out.print("Nome para remover: ");
                    String r = sc.nextLine();
                    arv.remover(new Pessoa(r,0));
                    break;

                case 4: arv.pre(); break;
                case 5: arv.em();  break;
                case 6: arv.pos(); break;

                case 7:
                    System.out.println("Altura: " + arv.altura());
                    break;

                case 8:
                    System.out.print("Nome para saber profundidade: ");
                    String p = sc.nextLine();
                    System.out.println("Profundidade: " +
                        arv.profundidade(new Pessoa(p,0)));
                    break;

                case 9:
                    System.out.print("Primeiro nome: ");
                    String a1 = sc.nextLine();
                    System.out.print("Segundo nome: ");
                    String a2 = sc.nextLine();
                    arv.caminhoEntre(new Pessoa(a1,0), new Pessoa(a2,0));
                    break;
            }

        } while (op != 0);

        sc.close();
    }
}

