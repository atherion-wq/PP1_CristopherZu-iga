.data
global_1: .word 0
global_2: .float 0.0
global_3: .word 0
.space 16
global_4: .float 0.0
.space 8
constante_cadena_1: .asciiz ""
global_5: .word constante_cadena_1
constante_float_1: .float 1.5
constante_float_2: .float 2.5
constante_float_3: .float 3.5
constante_cadena_2: .asciiz "Mensaje global"
constante_float_4: .float 2.0
constante_cadena_3: .asciiz "Ingrese un entero:"
constante_cadena_4: .asciiz "Ingrese un float:"
constante_cadena_5: .asciiz "Ingrese un char:"
constante_cadena_6: .asciiz "=== Entrada conservada: entero y float ==="
constante_cadena_7: .asciiz "Char conservado, esperado 1:"
constante_cadena_8: .asciiz "=== Aritmetica: esperado 36, -3, 81, -2, 1.25, -3 ==="
constante_float_5: .float 5.0
constante_float_6: .float 4.0
constante_float_7: .float -5.5
constante_float_8: .float -2147483648.0
constante_float_9: .float 2147483648.0
constante_cadena_9: .asciiz "=== Posfijos: esperado 5, 5, 1.5, 1.5 ==="
constante_float_10: .float 1.0
constante_cadena_10: .asciiz "=== Funciones: esperado 720, 21, 10, 21, 13, 1 ==="
constante_cadena_11: .asciiz "La siguiente suma debe dar 21:"
constante_cadena_12: .asciiz "=== Arreglos: esperado 30, 99, 0, 14, 7.0 ==="
constante_cadena_13: .asciiz "Elemento actualizado con el float ingresado:"
constante_cadena_14: .asciiz "=== Comparaciones: seis resultados 1 ==="
constante_float_11: .float 3.0
constante_cadena_15: .asciiz "=== Logica: esperado 0, 1, 1 ==="
constante_cadena_16: .asciiz "=== Debe elegir elif ==="
constante_cadena_17: .asciiz "ERROR: if"
constante_cadena_18: .asciiz "Correcto: elif"
constante_cadena_19: .asciiz "ERROR: else"
constante_cadena_20: .asciiz "=== Ciclos: esperado 6, 3, 1.5 ==="
constante_float_12: .float 0.0
constante_float_13: .float 0.5
constante_cadena_21: .asciiz "=== Cadenas ==="
constante_cadena_22: .asciiz "Texto local"
constante_cadena_23: .asciiz "Texto actualizado"
constante_cadena_24: .asciiz "FIN: prueba completada"

.text
.globl main

main:
li $t0, 10
sw $t0, global_1
l.s $f0, constante_float_1
s.s $f0, global_2
la $t0, global_3
li $t1, 5
mips_arreglo_1_inicio:
beq $t1, $zero, mips_arreglo_1_fin
nop
sw $zero, 0($t0)
addiu $t0, $t0, 4
addi $t1, $t1, -1
j mips_arreglo_1_inicio
nop
mips_arreglo_1_fin:
li $t0, 10
li $t3, 0
sll $t3, $t3, 2
la $t4, global_3
addu $t4, $t4, $t3
sw $t0, 0($t4)
li $t0, 20
li $t3, 1
sll $t3, $t3, 2
la $t4, global_3
addu $t4, $t4, $t3
sw $t0, 0($t4)
li $t0, 30
li $t3, 2
sll $t3, $t3, 2
la $t4, global_3
addu $t4, $t4, $t3
sw $t0, 0($t4)
li $t0, 40
li $t3, 3
sll $t3, $t3, 2
la $t4, global_3
addu $t4, $t4, $t3
sw $t0, 0($t4)
li $t0, 50
li $t3, 4
sll $t3, $t3, 2
la $t4, global_3
addu $t4, $t4, $t3
sw $t0, 0($t4)
la $t0, global_4
li $t1, 3
mips_arreglo_2_inicio:
beq $t1, $zero, mips_arreglo_2_fin
nop
sw $zero, 0($t0)
addiu $t0, $t0, 4
addi $t1, $t1, -1
j mips_arreglo_2_inicio
nop
mips_arreglo_2_fin:
l.s $f0, constante_float_1
li $t3, 0
sll $t3, $t3, 2
la $t4, global_4
addu $t4, $t4, $t3
s.s $f0, 0($t4)
l.s $f0, constante_float_2
li $t3, 1
sll $t3, $t3, 2
la $t4, global_4
addu $t4, $t4, $t3
s.s $f0, 0($t4)
l.s $f0, constante_float_3
li $t3, 2
sll $t3, $t3, 2
la $t4, global_4
addu $t4, $t4, $t3
s.s $f0, 0($t4)
la $t0, constante_cadena_2
sw $t0, global_5
jal funcion_principal
nop
li $v0, 10
syscall

funcion_factorial:
li $t9, 32
subu $sp, $sp, $t9
sw $fp, 24($sp)
sw $ra, 28($sp)
move $fp, $sp
lw $t0, 32($fp)
li $t1, 1
slt $t2, $t1, $t0
xori $t2, $t2, 1
sw $t2, 0($fp)
lw $t0, 0($fp)
beq $t0, $zero, L1
nop
li $v0, 1
j fin_funcion_factorial
nop

L1:
lw $t0, 32($fp)
sw $t0, 4($fp)
lw $t0, 32($fp)
li $t1, 1
sub $t2, $t0, $t1
sw $t2, 8($fp)
li $t9, 8
subu $sp, $sp, $t9
lw $t0, 8($fp)
sw $t0, 0($sp)
jal funcion_factorial
nop
li $t9, 8
addu $sp, $sp, $t9
sw $v0, 12($fp)
lw $t0, 4($fp)
lw $t1, 12($fp)
mul $t2, $t0, $t1
sw $t2, 16($fp)
lw $v0, 16($fp)
j fin_funcion_factorial
nop

fin_funcion_factorial:
move $sp, $fp
lw $ra, 28($sp)
lw $fp, 24($sp)
li $t9, 32
addu $sp, $sp, $t9
jr $ra
nop

funcion_sumarSeis:
li $t9, 32
subu $sp, $sp, $t9
sw $fp, 24($sp)
sw $ra, 28($sp)
move $fp, $sp
lw $t0, 32($fp)
lw $t1, 36($fp)
add $t2, $t0, $t1
sw $t2, 0($fp)
lw $t0, 0($fp)
lw $t1, 40($fp)
add $t2, $t0, $t1
sw $t2, 4($fp)
lw $t0, 4($fp)
lw $t1, 44($fp)
add $t2, $t0, $t1
sw $t2, 8($fp)
lw $t0, 8($fp)
lw $t1, 48($fp)
add $t2, $t0, $t1
sw $t2, 12($fp)
lw $t0, 12($fp)
lw $t1, 52($fp)
add $t2, $t0, $t1
sw $t2, 16($fp)
lw $v0, 16($fp)
j fin_funcion_sumarSeis
nop

fin_funcion_sumarSeis:
move $sp, $fp
lw $ra, 28($sp)
lw $fp, 24($sp)
li $t9, 32
addu $sp, $sp, $t9
jr $ra
nop

funcion_doble:
li $t9, 16
subu $sp, $sp, $t9
sw $fp, 8($sp)
sw $ra, 12($sp)
move $fp, $sp
l.s $f0, 16($fp)
l.s $f1, constante_float_4
mul.s $f2, $f0, $f1
s.s $f2, 0($fp)
l.s $f0, 0($fp)
j fin_funcion_doble
nop

fin_funcion_doble:
move $sp, $fp
lw $ra, 12($sp)
lw $fp, 8($sp)
li $t9, 16
addu $sp, $sp, $t9
jr $ra
nop

funcion_devolverChar:
li $t9, 8
subu $sp, $sp, $t9
sw $fp, 0($sp)
sw $ra, 4($sp)
move $fp, $sp
lw $v0, 8($fp)
j fin_funcion_devolverChar
nop

fin_funcion_devolverChar:
move $sp, $fp
lw $ra, 4($sp)
lw $fp, 0($sp)
li $t9, 8
addu $sp, $sp, $t9
jr $ra
nop

funcion_positivo:
li $t9, 16
subu $sp, $sp, $t9
sw $fp, 8($sp)
sw $ra, 12($sp)
move $fp, $sp
lw $t0, 16($fp)
li $t1, 0
slt $t2, $t1, $t0
sw $t2, 0($fp)
lw $v0, 0($fp)
j fin_funcion_positivo
nop

fin_funcion_positivo:
move $sp, $fp
lw $ra, 12($sp)
lw $fp, 8($sp)
li $t9, 16
addu $sp, $sp, $t9
jr $ra
nop

funcion_tocarGlobal:
li $t9, 16
subu $sp, $sp, $t9
sw $fp, 8($sp)
sw $ra, 12($sp)
move $fp, $sp
lw $t0, global_1
addi $t2, $t0, 1
sw $t2, 0($fp)
lw $t0, 0($fp)
sw $t0, global_1
lw $v0, global_1
j fin_funcion_tocarGlobal
nop

fin_funcion_tocarGlobal:
move $sp, $fp
lw $ra, 12($sp)
lw $fp, 8($sp)
li $t9, 16
addu $sp, $sp, $t9
jr $ra
nop

funcion_mostrarTexto:
li $t9, 8
subu $sp, $sp, $t9
sw $fp, 0($sp)
sw $ra, 4($sp)
move $fp, $sp
lw $a0, 8($fp)
li $v0, 4
syscall
li $a0, 10
li $v0, 11
syscall
li $v0, 0
j fin_funcion_mostrarTexto
nop

fin_funcion_mostrarTexto:
move $sp, $fp
lw $ra, 4($sp)
lw $fp, 0($sp)
li $t9, 8
addu $sp, $sp, $t9
jr $ra
nop

funcion_principal:
li $t9, 368
subu $sp, $sp, $t9
sw $fp, 360($sp)
sw $ra, 364($sp)
move $fp, $sp
la $a0, constante_cadena_3
li $v0, 4
syscall
li $a0, 10
li $v0, 11
syscall
li $v0, 5
syscall
sw $v0, 0($fp)
la $a0, constante_cadena_4
li $v0, 4
syscall
li $a0, 10
li $v0, 11
syscall
li $v0, 6
syscall
s.s $f0, 4($fp)
la $a0, constante_cadena_5
li $v0, 4
syscall
li $a0, 10
li $v0, 11
syscall
li $v0, 12
syscall
sw $v0, 8($fp)
la $a0, constante_cadena_6
li $v0, 4
syscall
li $a0, 10
li $v0, 11
syscall
lw $a0, 0($fp)
li $v0, 1
syscall
li $a0, 10
li $v0, 11
syscall
l.s $f12, 4($fp)
li $v0, 2
syscall
li $a0, 10
li $v0, 11
syscall
li $t9, 8
subu $sp, $sp, $t9
lw $t0, 8($fp)
sw $t0, 0($sp)
jal funcion_devolverChar
nop
li $t9, 8
addu $sp, $sp, $t9
sw $v0, 140($fp)
lw $t0, 140($fp)
sw $t0, 12($fp)
lw $t0, 12($fp)
lw $t1, 8($fp)
xor $t2, $t0, $t1
sltiu $t2, $t2, 1
sw $t2, 144($fp)
lw $t0, 144($fp)
sw $t0, 16($fp)
la $a0, constante_cadena_7
li $v0, 4
syscall
li $a0, 10
li $v0, 11
syscall
lw $a0, 16($fp)
li $v0, 1
syscall
li $a0, 10
li $v0, 11
syscall
la $a0, constante_cadena_8
li $v0, 4
syscall
li $a0, 10
li $v0, 11
syscall
li $t0, 4
addi $t2, $t0, 5
sw $t2, 148($fp)
li $t0, 7
li $t1, 3
sub $t2, $t0, $t1
sw $t2, 152($fp)
lw $t0, 148($fp)
lw $t1, 152($fp)
mul $t2, $t0, $t1
sw $t2, 156($fp)
lw $t0, 156($fp)
sw $t0, 20($fp)
lw $a0, 20($fp)
li $v0, 1
syscall
li $a0, 10
li $v0, 11
syscall
li $t0, -8
addi $t2, $t0, 5
sw $t2, 160($fp)
lw $t0, 160($fp)
sw $t0, 20($fp)
lw $a0, 20($fp)
li $v0, 1
syscall
li $a0, 10
li $v0, 11
syscall
li $t0, 3
li $t1, 4
li $t2, 1
mips_pot_1_inicio:
beq $t1, $zero, mips_pot_1_fin
nop
mul $t2, $t2, $t0
addi $t1, $t1, -1
j mips_pot_1_inicio
nop
mips_pot_1_fin:
sw $t2, 164($fp)
lw $t0, 164($fp)
sw $t0, 20($fp)
lw $a0, 20($fp)
li $v0, 1
syscall
li $a0, 10
li $v0, 11
syscall
li $t0, -17
li $t1, 5
bne $t1, $zero, mips_mod_1_divisor_valido
nop
li $v0, 10
syscall
mips_mod_1_divisor_valido:
li $t3, -1
move $t2, $zero
beq $t1, $t3, mips_mod_1_fin
nop
div $t0, $t1
mfhi $t2
mips_mod_1_fin:
sw $t2, 168($fp)
lw $t0, 168($fp)
sw $t0, 20($fp)
lw $a0, 20($fp)
li $v0, 1
syscall
li $a0, 10
li $v0, 11
syscall
l.s $f0, constante_float_5
l.s $f1, constante_float_6
mtc1 $zero, $f2
c.eq.s $f1, $f2
bc1t mips_div_1_error
nop
div.s $f2, $f0, $f1
j mips_div_1_fin
nop
mips_div_1_error:
li $v0, 10
syscall
mips_div_1_fin:
s.s $f2, 172($fp)
l.s $f0, 172($fp)
s.s $f0, 24($fp)
l.s $f12, 24($fp)
li $v0, 2
syscall
li $a0, 10
li $v0, 11
syscall
l.s $f0, constante_float_7
l.s $f1, constante_float_4
mtc1 $zero, $f2
c.eq.s $f1, $f2
bc1t mips_div_2_error
nop
div.s $f2, $f0, $f1
l.s $f0, constante_float_8
c.le.s $f0, $f2
bc1f mips_div_2_error
nop
l.s $f0, constante_float_9
c.lt.s $f2, $f0
bc1f mips_div_2_error
nop
floor.w.s $f2, $f2
mfc1 $t2, $f2
j mips_div_2_fin
nop
mips_div_2_error:
li $v0, 10
syscall
mips_div_2_fin:
sw $t2, 176($fp)
lw $t0, 176($fp)
sw $t0, 28($fp)
lw $a0, 28($fp)
li $v0, 1
syscall
li $a0, 10
li $v0, 11
syscall
la $a0, constante_cadena_9
li $v0, 4
syscall
li $a0, 10
li $v0, 11
syscall
li $t0, 5
sw $t0, 32($fp)
lw $t0, 32($fp)
sw $t0, 180($fp)
lw $t0, 180($fp)
addi $t2, $t0, 1
sw $t2, 32($fp)
lw $t0, 180($fp)
sw $t0, 36($fp)
lw $a0, 36($fp)
li $v0, 1
syscall
li $a0, 10
li $v0, 11
syscall
lw $t0, 32($fp)
sw $t0, 184($fp)
lw $t0, 184($fp)
li $t1, 1
sub $t2, $t0, $t1
sw $t2, 32($fp)
lw $a0, 32($fp)
li $v0, 1
syscall
li $a0, 10
li $v0, 11
syscall
l.s $f0, constante_float_1
s.s $f0, 40($fp)
l.s $f0, 40($fp)
s.s $f0, 188($fp)
l.s $f0, 188($fp)
l.s $f1, constante_float_10
add.s $f2, $f0, $f1
s.s $f2, 40($fp)
l.s $f0, 188($fp)
s.s $f0, 44($fp)
l.s $f12, 44($fp)
li $v0, 2
syscall
li $a0, 10
li $v0, 11
syscall
l.s $f0, 40($fp)
s.s $f0, 192($fp)
l.s $f0, 192($fp)
l.s $f1, constante_float_10
sub.s $f2, $f0, $f1
s.s $f2, 40($fp)
l.s $f12, 40($fp)
li $v0, 2
syscall
li $a0, 10
li $v0, 11
syscall
la $a0, constante_cadena_10
li $v0, 4
syscall
li $a0, 10
li $v0, 11
syscall
li $t9, 8
subu $sp, $sp, $t9
li $t0, 6
sw $t0, 0($sp)
jal funcion_factorial
nop
li $t9, 8
addu $sp, $sp, $t9
sw $v0, 196($fp)
lw $t0, 196($fp)
sw $t0, 48($fp)
lw $a0, 48($fp)
li $v0, 1
syscall
li $a0, 10
li $v0, 11
syscall
li $t9, 24
subu $sp, $sp, $t9
li $t0, 1
sw $t0, 0($sp)
li $t0, 2
sw $t0, 4($sp)
li $t0, 3
sw $t0, 8($sp)
li $t0, 4
sw $t0, 12($sp)
li $t0, 5
sw $t0, 16($sp)
li $t0, 6
sw $t0, 20($sp)
jal funcion_sumarSeis
nop
li $t9, 24
addu $sp, $sp, $t9
sw $v0, 200($fp)
lw $t0, 200($fp)
sw $t0, 52($fp)
lw $a0, 52($fp)
li $v0, 1
syscall
li $a0, 10
li $v0, 11
syscall
li $t9, 8
subu $sp, $sp, $t9
l.s $f0, constante_float_2
s.s $f0, 0($sp)
jal funcion_doble
nop
li $t9, 8
addu $sp, $sp, $t9
s.s $f0, 204($fp)
li $t9, 8
subu $sp, $sp, $t9
l.s $f0, 204($fp)
s.s $f0, 0($sp)
jal funcion_doble
nop
li $t9, 8
addu $sp, $sp, $t9
s.s $f0, 208($fp)
l.s $f0, 208($fp)
s.s $f0, 56($fp)
l.s $f12, 56($fp)
li $v0, 2
syscall
li $a0, 10
li $v0, 11
syscall
lw $t0, global_1
sw $t0, 212($fp)
jal funcion_tocarGlobal
nop
sw $v0, 216($fp)
lw $t0, 212($fp)
lw $t1, 216($fp)
add $t2, $t0, $t1
sw $t2, 220($fp)
lw $t0, 220($fp)
sw $t0, 60($fp)
la $a0, constante_cadena_11
li $v0, 4
syscall
li $a0, 10
li $v0, 11
syscall
lw $a0, 60($fp)
li $v0, 1
syscall
li $a0, 10
li $v0, 11
syscall
li $t0, 12
sw $t0, global_1
jal funcion_tocarGlobal
nop
sw $v0, 224($fp)
lw $t0, 224($fp)
sw $t0, 64($fp)
lw $a0, 64($fp)
li $v0, 1
syscall
li $a0, 10
li $v0, 11
syscall
li $t9, 8
subu $sp, $sp, $t9
lw $t0, 48($fp)
sw $t0, 0($sp)
jal funcion_positivo
nop
li $t9, 8
addu $sp, $sp, $t9
sw $v0, 228($fp)
lw $t0, 228($fp)
sw $t0, 68($fp)
lw $a0, 68($fp)
li $v0, 1
syscall
li $a0, 10
li $v0, 11
syscall
la $a0, constante_cadena_12
li $v0, 4
syscall
li $a0, 10
li $v0, 11
syscall
li $t0, 2
sw $t0, 72($fp)
lw $t0, 72($fp)
li $t1, 0
slt $t2, $t0, $t1
bne $t2, $zero, L2
nop
lw $t0, 72($fp)
li $t1, 5
slt $t2, $t0, $t1
xori $t2, $t2, 1
bne $t2, $zero, L2
nop
j L3
nop

L2:
li $v0, 10
syscall

L3:
lw $t3, 72($fp)
sll $t3, $t3, 2
la $t4, global_3
addu $t4, $t4, $t3
lw $t0, 0($t4)
sw $t0, 232($fp)
lw $t0, 232($fp)
sw $t0, 76($fp)
lw $a0, 76($fp)
li $v0, 1
syscall
li $a0, 10
li $v0, 11
syscall
lw $t0, 72($fp)
sw $t0, 236($fp)
lw $t0, 236($fp)
li $t1, 0
slt $t2, $t0, $t1
bne $t2, $zero, L4
nop
lw $t0, 236($fp)
li $t1, 5
slt $t2, $t0, $t1
xori $t2, $t2, 1
bne $t2, $zero, L4
nop
j L5
nop

L4:
li $v0, 10
syscall

L5:
li $t0, 99
lw $t3, 236($fp)
sll $t3, $t3, 2
la $t4, global_3
addu $t4, $t4, $t3
sw $t0, 0($t4)
lw $t0, 72($fp)
li $t1, 0
slt $t2, $t0, $t1
bne $t2, $zero, L6
nop
lw $t0, 72($fp)
li $t1, 5
slt $t2, $t0, $t1
xori $t2, $t2, 1
bne $t2, $zero, L6
nop
j L7
nop

L6:
li $v0, 10
syscall

L7:
lw $t3, 72($fp)
sll $t3, $t3, 2
la $t4, global_3
addu $t4, $t4, $t3
lw $t0, 0($t4)
sw $t0, 240($fp)
lw $t0, 240($fp)
sw $t0, 76($fp)
lw $a0, 76($fp)
li $v0, 1
syscall
li $a0, 10
li $v0, 11
syscall
li $t0, 80
addu $t0, $fp, $t0
li $t1, 4
mips_arreglo_3_inicio:
beq $t1, $zero, mips_arreglo_3_fin
nop
sw $zero, 0($t0)
addiu $t0, $t0, 4
addi $t1, $t1, -1
j mips_arreglo_3_inicio
nop
mips_arreglo_3_fin:
li $t0, 6
li $t3, 0
sll $t3, $t3, 2
li $t4, 80
addu $t4, $fp, $t4
addu $t4, $t4, $t3
sw $t0, 0($t4)
li $t0, 7
li $t3, 1
sll $t3, $t3, 2
li $t4, 80
addu $t4, $fp, $t4
addu $t4, $t4, $t3
sw $t0, 0($t4)
li $t0, 3
li $t1, 0
slt $t2, $t0, $t1
bne $t2, $zero, L8
nop
li $t0, 3
li $t1, 4
slt $t2, $t0, $t1
xori $t2, $t2, 1
bne $t2, $zero, L8
nop
j L9
nop

L8:
li $v0, 10
syscall

L9:
li $t3, 3
sll $t3, $t3, 2
li $t4, 80
addu $t4, $fp, $t4
addu $t4, $t4, $t3
lw $t0, 0($t4)
sw $t0, 244($fp)
lw $t0, 244($fp)
sw $t0, 76($fp)
lw $a0, 76($fp)
li $v0, 1
syscall
li $a0, 10
li $v0, 11
syscall
li $t0, 0
li $t1, 0
slt $t2, $t0, $t1
bne $t2, $zero, L10
nop
li $t0, 0
li $t1, 4
slt $t2, $t0, $t1
xori $t2, $t2, 1
bne $t2, $zero, L10
nop
j L11
nop

L10:
li $v0, 10
syscall

L11:
li $t0, 1
li $t1, 0
slt $t2, $t0, $t1
bne $t2, $zero, L12
nop
li $t0, 1
li $t1, 4
slt $t2, $t0, $t1
xori $t2, $t2, 1
bne $t2, $zero, L12
nop
j L13
nop

L12:
li $v0, 10
syscall

L13:
li $t3, 1
sll $t3, $t3, 2
li $t4, 80
addu $t4, $fp, $t4
addu $t4, $t4, $t3
lw $t0, 0($t4)
sw $t0, 248($fp)
lw $t0, 248($fp)
li $t1, 2
mul $t2, $t0, $t1
sw $t2, 252($fp)
lw $t0, 252($fp)
li $t3, 0
sll $t3, $t3, 2
li $t4, 80
addu $t4, $fp, $t4
addu $t4, $t4, $t3
sw $t0, 0($t4)
li $t0, 0
li $t1, 0
slt $t2, $t0, $t1
bne $t2, $zero, L14
nop
li $t0, 0
li $t1, 4
slt $t2, $t0, $t1
xori $t2, $t2, 1
bne $t2, $zero, L14
nop
j L15
nop

L14:
li $v0, 10
syscall

L15:
li $t3, 0
sll $t3, $t3, 2
li $t4, 80
addu $t4, $fp, $t4
addu $t4, $t4, $t3
lw $t0, 0($t4)
sw $t0, 256($fp)
lw $t0, 256($fp)
sw $t0, 76($fp)
lw $a0, 76($fp)
li $v0, 1
syscall
li $a0, 10
li $v0, 11
syscall
lw $t0, 72($fp)
li $t1, 0
slt $t2, $t0, $t1
bne $t2, $zero, L16
nop
lw $t0, 72($fp)
li $t1, 3
slt $t2, $t0, $t1
xori $t2, $t2, 1
bne $t2, $zero, L16
nop
j L17
nop

L16:
li $v0, 10
syscall

L17:
lw $t3, 72($fp)
sll $t3, $t3, 2
la $t4, global_4
addu $t4, $t4, $t3
l.s $f0, 0($t4)
s.s $f0, 260($fp)
li $t9, 8
subu $sp, $sp, $t9
l.s $f0, 260($fp)
s.s $f0, 0($sp)
jal funcion_doble
nop
li $t9, 8
addu $sp, $sp, $t9
s.s $f0, 264($fp)
l.s $f0, 264($fp)
s.s $f0, 96($fp)
l.s $f12, 96($fp)
li $v0, 2
syscall
li $a0, 10
li $v0, 11
syscall
li $t0, 100
addu $t0, $fp, $t0
li $t1, 2
mips_arreglo_4_inicio:
beq $t1, $zero, mips_arreglo_4_fin
nop
sw $zero, 0($t0)
addiu $t0, $t0, 4
addi $t1, $t1, -1
j mips_arreglo_4_inicio
nop
mips_arreglo_4_fin:
l.s $f0, constante_float_10
li $t3, 0
sll $t3, $t3, 2
li $t4, 100
addu $t4, $fp, $t4
addu $t4, $t4, $t3
s.s $f0, 0($t4)
l.s $f0, constante_float_4
li $t3, 1
sll $t3, $t3, 2
li $t4, 100
addu $t4, $fp, $t4
addu $t4, $t4, $t3
s.s $f0, 0($t4)
li $t0, 1
li $t1, 0
slt $t2, $t0, $t1
bne $t2, $zero, L18
nop
li $t0, 1
li $t1, 2
slt $t2, $t0, $t1
xori $t2, $t2, 1
bne $t2, $zero, L18
nop
j L19
nop

L18:
li $v0, 10
syscall

L19:
l.s $f0, 4($fp)
li $t3, 1
sll $t3, $t3, 2
li $t4, 100
addu $t4, $fp, $t4
addu $t4, $t4, $t3
s.s $f0, 0($t4)
la $a0, constante_cadena_13
li $v0, 4
syscall
li $a0, 10
li $v0, 11
syscall
li $t0, 1
li $t1, 0
slt $t2, $t0, $t1
bne $t2, $zero, L20
nop
li $t0, 1
li $t1, 2
slt $t2, $t0, $t1
xori $t2, $t2, 1
bne $t2, $zero, L20
nop
j L21
nop

L20:
li $v0, 10
syscall

L21:
li $t3, 1
sll $t3, $t3, 2
li $t4, 100
addu $t4, $fp, $t4
addu $t4, $t4, $t3
l.s $f0, 0($t4)
s.s $f0, 268($fp)
l.s $f0, 268($fp)
s.s $f0, 96($fp)
l.s $f12, 96($fp)
li $v0, 2
syscall
li $a0, 10
li $v0, 11
syscall
la $a0, constante_cadena_14
li $v0, 4
syscall
li $a0, 10
li $v0, 11
syscall
li $t0, 2
li $t1, 3
slt $t2, $t0, $t1
sw $t2, 272($fp)
lw $t0, 272($fp)
sw $t0, 108($fp)
lw $a0, 108($fp)
li $v0, 1
syscall
li $a0, 10
li $v0, 11
syscall
li $t0, 3
li $t1, 3
slt $t2, $t1, $t0
xori $t2, $t2, 1
sw $t2, 276($fp)
lw $t0, 276($fp)
sw $t0, 108($fp)
lw $a0, 108($fp)
li $v0, 1
syscall
li $a0, 10
li $v0, 11
syscall
l.s $f0, constante_float_6
l.s $f1, constante_float_11
c.lt.s $f1, $f0
li $t2, 0
bc1f mips_comparacion_float_1_fin
nop
li $t2, 1
mips_comparacion_float_1_fin:
sw $t2, 280($fp)
lw $t0, 280($fp)
sw $t0, 108($fp)
lw $a0, 108($fp)
li $v0, 1
syscall
li $a0, 10
li $v0, 11
syscall
l.s $f0, constante_float_6
l.s $f1, constante_float_6
c.le.s $f1, $f0
li $t2, 0
bc1f mips_comparacion_float_2_fin
nop
li $t2, 1
mips_comparacion_float_2_fin:
sw $t2, 284($fp)
lw $t0, 284($fp)
sw $t0, 108($fp)
lw $a0, 108($fp)
li $v0, 1
syscall
li $a0, 10
li $v0, 11
syscall
li $t0, 4
mtc1 $t0, $f0
cvt.s.w $f0, $f0
l.s $f1, constante_float_6
c.eq.s $f0, $f1
li $t2, 0
bc1f mips_comparacion_float_3_fin
nop
li $t2, 1
mips_comparacion_float_3_fin:
sw $t2, 288($fp)
lw $t0, 288($fp)
sw $t0, 108($fp)
lw $a0, 108($fp)
li $v0, 1
syscall
li $a0, 10
li $v0, 11
syscall
li $t0, 4
li $t1, 5
xor $t2, $t0, $t1
sltu $t2, $zero, $t2
sw $t2, 292($fp)
lw $t0, 292($fp)
sw $t0, 108($fp)
lw $a0, 108($fp)
li $v0, 1
syscall
li $a0, 10
li $v0, 11
syscall
la $a0, constante_cadena_15
li $v0, 4
syscall
li $a0, 10
li $v0, 11
syscall
li $t0, 1
li $t1, 0
and $t2, $t0, $t1
sw $t2, 296($fp)
lw $t0, 296($fp)
sw $t0, 112($fp)
lw $a0, 112($fp)
li $v0, 1
syscall
li $a0, 10
li $v0, 11
syscall
li $t0, 1
li $t1, 0
or $t2, $t0, $t1
sw $t2, 300($fp)
lw $t0, 300($fp)
sw $t0, 112($fp)
lw $a0, 112($fp)
li $v0, 1
syscall
li $a0, 10
li $v0, 11
syscall
li $t0, 0
xori $t2, $t0, 1
sw $t2, 304($fp)
lw $t0, 304($fp)
sw $t0, 112($fp)
lw $a0, 112($fp)
li $v0, 1
syscall
li $a0, 10
li $v0, 11
syscall
la $a0, constante_cadena_16
li $v0, 4
syscall
li $a0, 10
li $v0, 11
syscall
lw $t0, 48($fp)
li $t1, 0
slt $t2, $t0, $t1
sw $t2, 308($fp)
lw $t0, 308($fp)
beq $t0, $zero, L23
nop
la $a0, constante_cadena_17
li $v0, 4
syscall
li $a0, 10
li $v0, 11
syscall
j L22
nop

L23:
lw $t0, 48($fp)
li $t1, 720
xor $t2, $t0, $t1
sltiu $t2, $t2, 1
sw $t2, 312($fp)
lw $t0, 312($fp)
beq $t0, $zero, L24
nop
la $a0, constante_cadena_18
li $v0, 4
syscall
li $a0, 10
li $v0, 11
syscall
j L22
nop

L24:
la $a0, constante_cadena_19
li $v0, 4
syscall
li $a0, 10
li $v0, 11
syscall

L22:
la $a0, constante_cadena_20
li $v0, 4
syscall
li $a0, 10
li $v0, 11
syscall
li $t0, 0
sw $t0, 116($fp)

principal_for_1_init:
li $t0, 0
sw $t0, 120($fp)

principal_for_1_cond:
lw $t0, 120($fp)
li $t1, 3
slt $t2, $t0, $t1
sw $t2, 316($fp)
lw $t0, 316($fp)
bne $t0, $zero, principal_for_1_bloque
nop
j principal_for_1_end
nop

principal_for_1_inc:
lw $t0, 120($fp)
sw $t0, 320($fp)
lw $t0, 320($fp)
addi $t2, $t0, 1
sw $t2, 120($fp)
j principal_for_1_cond
nop

principal_for_1_bloque:

principal_for_2_init:
li $t0, 0
sw $t0, 124($fp)

principal_for_2_cond:
lw $t0, 124($fp)
li $t1, 4
slt $t2, $t0, $t1
sw $t2, 324($fp)
lw $t0, 324($fp)
bne $t0, $zero, principal_for_2_bloque
nop
j principal_for_2_end
nop

principal_for_2_inc:
lw $t0, 124($fp)
sw $t0, 328($fp)
lw $t0, 328($fp)
addi $t2, $t0, 1
sw $t2, 124($fp)
j principal_for_2_cond
nop

principal_for_2_bloque:
lw $t0, 124($fp)
li $t1, 2
xor $t2, $t0, $t1
sltiu $t2, $t2, 1
sw $t2, 332($fp)
lw $t0, 332($fp)
beq $t0, $zero, L25
nop
j principal_for_2_end
nop

L25:
lw $t0, 116($fp)
addi $t2, $t0, 1
sw $t2, 336($fp)
lw $t0, 336($fp)
sw $t0, 116($fp)
j principal_for_2_inc
nop

principal_for_2_end:
j principal_for_1_inc
nop

principal_for_1_end:
lw $a0, 116($fp)
li $v0, 1
syscall
li $a0, 10
li $v0, 11
syscall
li $t0, 0
sw $t0, 128($fp)

inicioWhile1:
li $t0, 1
beq $t0, $zero, salidaWhile1
nop
lw $t0, 128($fp)
sw $t0, 340($fp)
lw $t0, 340($fp)
addi $t2, $t0, 1
sw $t2, 128($fp)
lw $t0, 128($fp)
li $t1, 3
xor $t2, $t0, $t1
sltiu $t2, $t2, 1
sw $t2, 344($fp)
lw $t0, 344($fp)
beq $t0, $zero, L26
nop
j salidaWhile1
nop

L26:
j inicioWhile1
nop

salidaWhile1:
lw $a0, 128($fp)
li $v0, 1
syscall
li $a0, 10
li $v0, 11
syscall
l.s $f0, constante_float_12
s.s $f0, 132($fp)

inicioWhile2:
l.s $f0, 132($fp)
l.s $f1, constante_float_1
c.lt.s $f0, $f1
li $t2, 0
bc1f mips_comparacion_float_4_fin
nop
li $t2, 1
mips_comparacion_float_4_fin:
sw $t2, 348($fp)
lw $t0, 348($fp)
beq $t0, $zero, salidaWhile2
nop
l.s $f0, 132($fp)
l.s $f1, constante_float_13
add.s $f2, $f0, $f1
s.s $f2, 352($fp)
l.s $f0, 352($fp)
s.s $f0, 132($fp)
j inicioWhile2
nop

salidaWhile2:
l.s $f12, 132($fp)
li $v0, 2
syscall
li $a0, 10
li $v0, 11
syscall
la $a0, constante_cadena_21
li $v0, 4
syscall
li $a0, 10
li $v0, 11
syscall
li $t9, 8
subu $sp, $sp, $t9
lw $t0, global_5
sw $t0, 0($sp)
jal funcion_mostrarTexto
nop
li $t9, 8
addu $sp, $sp, $t9
la $t0, constante_cadena_1
sw $t0, 136($fp)
la $t0, constante_cadena_22
sw $t0, 136($fp)
li $t9, 8
subu $sp, $sp, $t9
lw $t0, 136($fp)
sw $t0, 0($sp)
jal funcion_mostrarTexto
nop
li $t9, 8
addu $sp, $sp, $t9
la $t0, constante_cadena_23
sw $t0, 136($fp)
lw $a0, 136($fp)
li $v0, 4
syscall
li $a0, 10
li $v0, 11
syscall
la $a0, constante_cadena_24
li $v0, 4
syscall
li $a0, 10
li $v0, 11
syscall

fin_funcion_principal:
move $sp, $fp
lw $ra, 364($sp)
lw $fp, 360($sp)
li $t9, 368
addu $sp, $sp, $t9
jr $ra
nop
