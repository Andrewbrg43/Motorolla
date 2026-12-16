Instructions

Andrew Brgan, Bryson Sulkowski, Christian Cortina

THE WINDOW

Top row:
Load program (.s19) into RAM      choose an S19 file, it is loaded into RAM
drop down list                    load one of the built in example programs into RAM
Load ROM (.s19)                   replace the monitor with a different ROM, then reset the CPU
Restore monitor ROM               put the built in monitor back and reset

Second row:
Pause / Run     stop or start the CPU
Step            run exactly one instruction (pauses first)
Clear RAM       set all RAM to 00 and reset the CPU 
Slider          how many instructions run per second 

Display         the six digits
Hex keypad      keys 0 to F, click them with the mouse. RESET restarts the CPU
Terminal        text the CPU sends to the terminal. Clear terminal empties it
ASCII keyboard  click in the box and type, each key you type is sent to the CPU
CPU box         state (RUNNING, PAUSED, WAITING, HALTED), A, B, X, SP, PC, the condition codes
Memory box      type an address in hex and press Show to see 96 bytes. IO addresses show as --.
                The Poke row writes one byte, ROM ignores it
Bottom line     messages, for example what was just loaded

Loading a program does not run it. Programs are started from the keypad, the bottom line says how.


THE MONITOR

Keys 0 to F are hex digits. other keys are functions
A = AUTO      run the program at $0100
B = BACK      previous address
C = CHANGE    change the byte at the shown address
D = DO        run the program at the shown address
E = EXAM      look at memory
F = FORWARD   next address


TESTS TO PROVE ITS WORKING


TEST 1 - examine, change and step through memory

Click E
Expected: 000000

Click 0, 2, 0, 0

Click C, then 4, 2
Expected: 020042 (the byte at $0200 is now 42)

Click F
Expected: 020100 (address $0201, byte 00)

Click C, then A, B
Expected: 0201AB (the byte at $0201 is now AB)

Click B
Expected: 020042 ($0200 actually got changes and going back reflects this)

In the Memory box type 0200 and click Show.
Expected: your changes stuck


TEST 2 - ROM is read only

Click RESET, then E, F, 0, 0, 0
Expected: F0007E (address $F000, the first byte of the jump table is 7E).

Click C, then 0, 0
Expected: still F0007E, ROM cannot be changed.


TEST 3 - Sum N (iterative)

Choose Sum N (iterative)

Click A
Expected: the display shows n- 

Click 3 (how many values)
Expected: the number 3 appears for a moment on the right, then the display changes to 1- 00 

Click 1, 0 (first value 10)
Expected: the right hand digits show 01 and then 10, then after a short pause the display changes to 2- 00.

Click 2, 0 (second value 20)
Expected: right hand digits 02 then 20, then 3- 00.

Click F, F (third value FF)
Expected: right hand digits 0F then FF, then the result.
The result is S-012F (S not a 5, a dash, then 012F). Because: 10 + 20 + FF = 12F 

Click any key
Expected: back to HELLO.


TEST 4 - Sum N (recursive)

Choose Sum N (recursive)
Enter the same values as previous test (3, then 10, 20, FF).

you cant really see the process, so you kinda have to go through the code to check that this was done recursively

essentially this one adds the numbers with a subroutine that calls itself, each call pushes its value on the stack, calls itself for the rest of the list, then pulls its value back and adds it. 

TEST 5 - oscillating counter

Choose oscillating counter

Expected: the left of the display shows UP and the right hand digits count 00, 01, 02, up to 20.
At 20 the left changes to dn and it counts back down 1F, 1E, to 00. Then it shows UP again and counts up again.



TEST 6 - clock

Choose Clock (HH.MM.SS), click Load example, then click A.

To see it rollover without editing the speed, the clock keeps hours, minutes and seconds as decimal digits at $0200, $0201 and $0202. While the clock is running use the Poke row of the Memory box:
Poke 0200 = 23 
Poke 0201 = 59 
Poke 0202 = 00 
Expected: the display jumps to 23.59.00 then counts up till rolling over


TEST 7 - ASCII keyboard and terminal

Choose Keyboard echo (peripheral check)
Click once in the ASCII keyboard box. 
Type whatever you want
Expected: the same text appears in the terminal as you type. "Last key sent" shows each key and its code. Enter starts a new line and Backspace deletes.

This is only a check that the keyboard and terminal are wired up. It is not the peripheral demonstration.


TEST 8 - Demo 1: key code viewer 

This demo shows the input and the output working through an interrupt. The main program does nothing but wait, it never reads the keyboard itself. Each key press interrupts the CPU and the interrupt routine prints the character and its ASCII code in hex.

Choose key code viewer (keyboard interrupt)Expected: the terminal is cleared.
Click in the keyboard box and type a
Expected: the terminal shows   a = 61

Type A (Shift+a)
Expected: a new line   A = 41  

Type z, then 7, then ~
Expected: z = 7A   then   7 = 37   then   ~ = 7E

Press Enter, then Tab, then the space bar
Expected: . = 0D   then   . = 09   then (a space)  = 20   


TEST 9 - Demo 2: counter interrupt

This demo shows the main program running and displaying, an interrupt taking over, and then the main program resuming.
Choose counter interrupted by the keyboard

Expected: the two right hand digits of the display count up in hex, 00, 01, 02 ... about five times a second. The terminal is empty.

Click in the keyboard box and type something
Expected, the counter freezes, the left of the display shows Int, and x appears on the terminal. This is the interrupt routine running instead of the main program.

The program stores the address of its interrupt routine. When a key is typed the keyboard raises IRQ, the monitor's interrupt routine saves the character and calls hook, hook shows Int, prints the character, waits and returns. The CPU then restores the registers and the main loop continues exactly where it was.


TEST 10 - the interrupts share the one IRQ line

Choose the echo program again

Click Pause, then click a keypad key and type a letter in the keyboard box, then click Run.

Expected: the letter appears in the terminal. Both devices raised the same IRQ line, the monitor's interrupt routine checked the keypad status and then the keyboard status and handled each one that had a key waiting. The echo program ignores the keypad, so the 5 just sits waiting: type 00E0 in the memory box and click Show to see $E0 = FF and $E1 = 05.


TEST 11 - loading your own files

Load program (.s19) into RAM: choose a file 
Expected: the bottom line says how many bytes were loaded, then click A to run it.

Load ROM (.s19): choose a ROM file, 
Expected: the CPU resets and boots into it. Restore monitor ROM brings the built in monitor back.


THE HARDWARE (memory map)

$0000-$7FFF   RAM
$C000         keypad data    	 read gives the key 0-F and clears the flag. Writes are ignored.
$C001         keypad status 	 bit 7 = a key is waiting
$C010         keyboard data 	 read gives the ASCII code and clears the flag. Writes are ignored.
$C011         keyboard status	 bit 7 = a character is waiting
$C020         terminal data  	 write a character. $0D or $0A = new line, $08 = backspace, $0C = clear. Reads give $FF.
$C110-$C115   the six display digits, 	left to right. Write only (reads give $FF).
$F000-$FFFF   monitor ROM. Vectors: 	$FFF8 IRQ, $FFFA SWI, $FFFC NMI, $FFFE RESET.
Everything else is unmapped: reads 	give $00, writes are ignored.

LOADING CUSTOM PROGRAMS
if you make a custom program and load it, make sure it starts at $0100 for ease of use, do ORG $0100 at the top of the file

