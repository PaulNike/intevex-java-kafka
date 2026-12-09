package pe.intevex.orders.payment;

/**
 * Sealed: solo estos tres tipos pueden implementar PaymentMethod. Nadie más.
 */
public sealed interface PaymentMethod permits Card, Yape, BankTransfer {
}
