Andrew Brgan, Bryson Sulkowski, Christian Cortina


The register display shows A, B, X, SP, PC and CCR. The CCR bits are shown as 1 1 H I N Z V C. H is half carry, I is the interrupt mask, N is negative, Z is zero, V is overflow and C is carry. The I bit is 1 after a reset, so CCR starts at $D0.


COMMANDS

  loadram             load an S19 file into RAM 
  loadrom             load an S19 file as ROM (then resets the CPU)
  reset               reset the CPU (PC = reset vector at $FFFE/$FFFF)
  step [n]            run 1 instruction
  run                 run until WAI, an illegal opcode, or 1,000,000 steps
  regs                show A, B, X, SP, PC and the condition codes
  mem <addr> [len]    hex dump of memory (default length $40)
  map                 show which address ranges are RAM / ROM / IO
  poke <addr> <val>   write one byte like the CPU would
  setpc <addr>        set the program counter by hand
  irq / nmi           request an interrupt
  clearram            set all RAM to 0
  clearrom            remove all ROM contents
  ioport              map an output port at $8000
  help                shows this text
  quit                exit

$0000 - $7FFF is RAM. $8000 - $FFFF is unmapped until a something is put there. The vectors are at $FFF8 (IRQ), $FFFA (SWI), $FFFC (NMI) and $FFFE (RESET). Each address holds one byte (two hex digits), so mem shows one pair per address.

loadram and rom might take a second, just watch the toolbar until it shows up


you should probably do a reset after each test as you will change flags and content of memory, etc

either restart the program or do this
clearrom
clearram
reset

the order does matter


TEST 1: load file

loadram (select 6800b1.s19)
Expected: Loaded 16 bytes as RAM, and PC set to $0000.

run
Expected: Ran 4 instruction(s). The CPU is in WAI. A = $04, SP = $FFF9, PC = $0009.

mem b0 4
Expected: 00B0: FF 04 FF FF

mem a0 3
Expected: 00A0: 04 03 05

SP is $FFF9 because SP was never set, so the 7 bytes WAI pushes wrap down from 0.


TEST 2: stepping

loadram (select 6800b1.s19)
Expected: Loaded 16 bytes as RAM, and PC set to $0000.

step
Expected: Executing opcode $86 at $0000. A = $04, PC = $0002.

step
Expected: Executing opcode $20 at $0002. PC = $0006

step
Expected: Executing opcode $97 at $0006. PC = $0008.

step
Expected: Executing opcode $3E at $0008. SP = $FFF9, PC = $0009.

step
Expected: CPU is in WAI (waiting for interrupt). Nothing more runs.

you could also do step 3, instead of doing that 3 times


TEST 3: condition codes

poke 0 86
Expected: Wrote $86 to $0000.

poke 1 80
Expected: Wrote $80 to $0001.

setpc 0
Expected: PC set.

step
Expected: Executing opcode $86 at $0000. A = $80, CCR = $D8 (bits 1 1 0 1 1 0 0 0). The result is negative so N = 1.

RESET FROM SCRATCH HERE

poke 0 86
Expected: Wrote $86 to $0000.

poke 1 00
Expected: Wrote $00 to $0001.

setpc 0
Expected: PC set.

step
Expected: A = $00, CCR = $D4 (bits 1 1 0 1 0 1 0 0). The result is zero so Z = 1.

RESET FROM SCRATCH HERE

poke 0 0D
Expected: Wrote $0D to $0000.

poke 1 0B
Expected: Wrote $0B to $0001.

poke 2 0E
Expected: Wrote $0E to $0002.

setpc 0
Expected: PC set.

step 3
Expected: CCR = $C3 (bits 1 1 0 0 0 0 1 1). SEC set C, SEV set V, CLI cleared I.


TEST 4: look at and change RAM

poke 30 AB
Expected: Wrote $AB to $0030.

mem 30 2
Expected: 0030: AB 00

poke 31 CD
Expected: Wrote $CD to $0031.

mem 30 4
Expected: 0030: AB CD 00 00

mem 0 20
Expected: two rows of 16 bytes, all being 00


TEST 5: ROM and RAM together

loadrom (select sample_rom.s19)
Expected: Loaded 12 bytes as ROM, and CPU reset after ROM load. PC = $F000 (from the reset vector).

map
Expected:
$0000 - $7FFF  RAM
$8000 - $EFFF  unmapped (reads return $00)
$F000 - $F003  ROM
$F004 - $FFF7  unmapped (reads return $00)
$FFF8 - $FFFF  ROM

loadram (select sample_ram.s19)
Expected: Loaded 11 bytes as RAM, and PC set to $0000.

reset
Expected: CPU reset. PC = $F000 (the reset vector in the ROM points there).

step 4
Expected: opcodes $7E at $F000, $86 at $0000, $C6 at $0002, $1B at $0004.
A = $0A, B = $0A, PC = $0005.

reset
Expected: CPU reset. PC = $F000, A = $00, B = $00.

run
Expected: Ran 35 instruction(s). The CPU is in WAI. A = $37, SP = $FFF9, PC = $000B.

mem 20 1
Expected: 0020: 37 (55 in hex)


TEST 6: ROM cannot be overwritten

loadrom (select sample_rom.s19)
Expected: Loaded 12 bytes as ROM, and PC = $F000.

mem FFF8 8
Expected: FFF8: F0 03 F0 03 F0 03 F0 00

poke FFF8 99
Expected: Nothing changed: $FFF8 is not writable (ROM).

mem FFF8 8
Expected: still FFF8: F0 03 F0 03 F0 03 F0 00

RESET FROM SCRATCH HERE

loadram (select sample_rom.s19)
Expected: Loaded 0 bytes as RAM, then a warning that 12 bytes could not be stored (first one at $F000) because that address is not RAM.


TEST 7: unmapped addresses return a dummy value

mem 9000 4
Expected: 9000: 00 00 00 00

poke 9000 55
Expected: Nothing changed: $9000 is not writable (unmapped).

mem 9000 4
Expected: still 9000: 00 00 00 00


TEST 8: clearing memory

loadrom (select sample_rom.s19)
Expected: Loaded 12 bytes as ROM, and PC = $F000.

poke 30 AB
Expected: Wrote $AB to $0030.

clearram
Expected: All RAM set to $00.

mem 30 2
Expected: 0030: 00 00

clearrom
Expected: ROM removed.

map
Expected: $0000 - $7FFF RAM, then $8000 - $FFFF unmapped (reads return $00).


TEST 9: IO port

ioport
Expected: Demo output port mapped at $8000. Try: poke 8000 41

map
Expected: the map now includes $8000 - $8000 IO.

poke 8000 41
Expected: [DemoPort $8000] CPU wrote $41, then Wrote $41 to $8000.

mem 8000 2
Expected: 8000: IO 00 

program has to be quit out of here cause you cant remove IO device after you do it

TEST 10: interrupts

loadrom (select sample_rom.s19)
Expected: Loaded 12 bytes as ROM, and PC = $F000.

poke 0 8E
Expected: Wrote $8E to $0000.

poke 1 01
Expected: Wrote $01 to $0001.

poke 2 FF
Expected: Wrote $FF to $0002.

poke 3 0E
Expected: Wrote $0E to $0003.

poke 4 20
Expected: Wrote $20 to $0004.

poke 5 FE
Expected: Wrote $FE to $0005.

setpc 0
Expected: PC set.

step 3
Expected: SP = $01FF, PC = $0004, CCR = $C0

irq
Expected: IRQ requested.

step
Expected: SP = $01F8, PC = $F003, CCR = $D0. The CPU pushed its registers, set I, and loaded PC from the IRQ vector. 
Executing opcode $20 at $0004 is still printed, but the interrupt was taken instead of that instruction.

step
Expected: Executing opcode $3B at $F003. SP = $01FF, PC = $0004, CCR = $C0. RTI restored everything.

RESET FROM SCRATCH HERE

loadrom (select sample_rom.s19)
Expected: Loaded 12 bytes as ROM, and PC = $F000.

setpc 0
Expected: PC set.

nmi
Expected: NMI requested (it is always taken).

step
Expected: PC = $F003, SP = $FFF9, CCR = $D0. 
Instructions run since reset is 0 because the interrupt used up the step.


TEST 11: illegal opcode and bad input

poke 0 02
Expected: Wrote $02 to $0000.

setpc 0
Expected: PC set.

step
Expected: Executing opcode $02 at $0000. PC = $0001.

step
Expected: CPU HALTED: Illegal opcode $02 at $0000

loadram (incorrect file)
Expected: Could not load file: (whatever reason it cant load)

mem zzr
Expected: Error: that is not a valid hex number.

sgjsg
Expected: Unknown command 'foo'. Type 'help'.


TEST 12: running a program twice

loadrom (choose sample_rom.s19)
Expected: Loaded 12 bytes as ROM, and PC = $F000.

loadram (choose sample_ram.s19)
Expected: Loaded 11 bytes as RAM, and PC set to $0000.

reset
Expected: PC = $F000.

run
Expected: Ran 35 instruction(s). A = $37, SP = $FFF9, PC = $000B.

reset
Expected: PC = $F000.

run
Expected: Ran 3 instruction(s), then CPU HALTED: Illegal opcode $00 at $0001.

To run it properly, load sample_ram.s19 again first.

