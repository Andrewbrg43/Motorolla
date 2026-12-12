

*hardware addresses
DIG0    EQU     $C110
DIG5    EQU     $C115
KPDATA  EQU     $C000
KPSTAT  EQU     $C001
KBDATA  EQU     $C010
KBSTAT  EQU     $C011
TERM    EQU     $C020

*monitor RAM variables
KEYFLG  EQU     $00E0
KEYBUF  EQU     $00E1
CHRFLG  EQU     $00E2
CHRBUF  EQU     $00E3
USRIRQ  EQU     $00E4
ADDR    EQU     $00E6
STATE   EQU     $00E8
COUNT   EQU     $00E9
TMP     EQU     $00EA
DIGADD  EQU     $00F0

*constants
STIDLE  EQU     0
STADDR  EQU     1
STCMD   EQU     2
STDATA  EQU     3
USERBASE EQU    $0100
STACKTOP EQU    $7FFF


*user programs call these fixed addresses
ORG     $F000
JMP     XCLRDISP        $F000 CLRDISP
JMP     XNXTDIG         $F003 NXTDIG
JMP     XOUTHEX         $F006 OUTHEX
JMP     XOUTHEX2        $F009 OUTHEX2
JMP     XHEX2SEG        $F00C HEX2SEG
JMP     XGETKEY         $F00F GETKEY
JMP     XGETCHAR        $F012 GETCHAR
JMP     XPUTCHAR        $F015 PUTCHAR
JMP     XDELAY          $F018 DELAY
JMP     XSHOW6          $F01B SHOW6


*start of the monitor
        ORG     $F100
RESET   LDS     #STACKTOP
        SEI
        CLR     KEYFLG
        CLR     CHRFLG
        CLR     STATE
        LDX     #NOHOOK
        STX     USRIRQ
        JSR     XCLRDISP
        JSR     SHOWHELLO
        CLI

*wait for a key, then act
MAIN    JSR     XGETKEY
        TAB
        LDAA    STATE
        BEQ     IDLEK
        CMPA    #STADDR
        BNE     MAIN1
        JMP     ADDRK
MAIN1   CMPA    #STDATA
        BNE     CMDK
        JMP     DATAK

*idle
IDLEK   CMPB    #$0E
        BEQ     STARTEXAM
        CMPB    #$0A
        BEQ     AUTORUN
        JMP     MAIN

*command state
CMDK    CMPB    #$0F
        BEQ     FWD
        CMPB    #$0B
        BEQ     BACK
        CMPB    #$0C
        BEQ     CHANGE
        CMPB    #$0D
        BEQ     GORUN
        CMPB    #$0E
        BEQ     STARTEXAM
        CMPB    #$0A
        BEQ     AUTORUN
        JMP     MAIN

*next address
FWD     LDX     ADDR
        INX
        STX     ADDR
        JSR     SHOWADDR
        JMP     MAIN

*previous address
BACK    LDX     ADDR
        DEX
        STX     ADDR
        JSR     SHOWADDR
        JMP     MAIN

*the next 2 digits typed replace the byte at ADDR
CHANGE  LDAA    #STDATA
        STAA    STATE
        LDAA    #2
        STAA    COUNT
        JMP     MAIN

*run the program at ADDR
GORUN   CLR     KEYFLG
        CLR     CHRFLG
        LDX     ADDR
        JSR     0,X
        JSR     GOHOME
        JMP     MAIN

*run the program at $0100
AUTORUN CLR     KEYFLG
        CLR     CHRFLG
        LDX     #USERBASE
        JSR     0,X
        JSR     GOHOME
        JMP     MAIN

*start typing an address
STARTEXAM CLR   ADDR
        CLR     ADDR+1
        LDAA    #STADDR
        STAA    STATE
        LDAA    #4
        STAA    COUNT
        JSR     SHOWADDR
        JMP     MAIN

*typing address digits
ADDRK   TBA
        JSR     SHIFTIN
        JSR     SHOWADDR
        DEC     COUNT
        BNE     ADDRK2
        LDAA    #STCMD
        STAA    STATE
ADDRK2  JMP     MAIN

*typing data digits
DATAK   TBA
        ANDA    #$0F
        LDX     ADDR
        LDAB    0,X
        ASLB
        ASLB
        ASLB
        ASLB
        ABA
        STAA    0,X
        JSR     SHOWADDR
        DEC     COUNT
        BNE     DATAK2
        LDAA    #STCMD
        STAA    STATE
DATAK2  JMP     MAIN

*go back to the HELLO screen after a user program returns
GOHOME  CLR     KEYFLG
        CLR     CHRFLG
        CLR     STATE
        LDX     #NOHOOK
        STX     USRIRQ
        JSR     SHOWHELLO
        RTS

SHOWHELLO LDX   #HELLO
        JSR     XSHOW6
        RTS

*shift the digit in A into the 16 bit ADDR
SHIFTIN ANDA    #$0F
        LDAB    #4
SHI1    ASL     ADDR+1
        ROL     ADDR
        DECB
        BNE     SHI1
        ORAA    ADDR+1
        STAA    ADDR+1
        RTS

*show ADDR and the byte stored there
SHOWADDR JSR    XREDIS
        LDAA    ADDR
        JSR     XOUTHEX2
        LDAA    ADDR+1
        JSR     XOUTHEX2
        LDX     ADDR
        LDAA    0,X
        JSR     XOUTHEX2
        RTS


*shared IRQ line, so ask each device in turn
IRQSVC  CLRB
        LDAA    KPSTAT
        BPL     IRQ1
        LDAA    KPDATA
        STAA    KEYBUF
        LDAA    #$FF
        STAA    KEYFLG
        INCB
IRQ1    LDAA    KBSTAT
        BPL     IRQ2
        LDAA    KBDATA
        STAA    CHRBUF
        LDAA    #$FF
        STAA    CHRFLG
        INCB
IRQ2    TSTB
        BEQ     IRQ3
        LDX     USRIRQ
        JSR     0,X
IRQ3    RTI

NOHOOK  RTS
SWISVC  RTI
NMISVC  RTI


*blank all six digits and point DIGADD at the first one
XCLRDISP LDX    #DIG0
CLD1    CLR     0,X
        INX
        CPX     #DIG5+1
        BNE     CLD1
        JSR     XREDIS
        RTS

*DIGADD = DIGADD + 1
XNXTDIG LDX     DIGADD
        INX
        STX     DIGADD
        RTS


XOUTCH  LDX     DIGADD
        STAA    0,X
        INX
        STX     DIGADD
        RTS

*DIGADD = first digit.
XREDIS  LDX     #DIG0
        STX     DIGADD
        RTS

*A = value -> A = segment pattern. B kept.
XHEX2SEG PSHB
        ANDA    #$0F
        TAB
        LDX     #SEGTAB
HX1     TSTB
        BEQ     HX2
        INX
        DECB
        BRA     HX1
HX2     LDAA    0,X
        PULB
        RTS

*show low nibble of A as one hex digit, then advance
XOUTHEX JSR     XHEX2SEG
        JSR     XOUTCH
        RTS

*show A as two hex digits (high first), then advance twice
XOUTHEX2 PSHA
        LSRA
        LSRA
        LSRA
        LSRA
        JSR     XOUTHEX
        PULA
        JSR     XOUTHEX
        RTS

* wait until a keypad key has been pressed, return it in A.
XGETKEY CLI
GK1     LDAA    KEYFLG
        BEQ     GK1
        SEI
        LDAA    KEYBUF
        CLR     KEYFLG
        CLI
        RTS

*same idea for the ASCII keyboard
XGETCHAR CLI
GC1     LDAA    CHRFLG
        BEQ     GC1
        SEI
        LDAA    CHRBUF
        CLR     CHRFLG
        CLI
        RTS

*send A to the terminal
XPUTCHAR STAA   TERM
        RTS

*waste time. X = count (1-65535, 0 means 65536)
XDELAY  DEX
        BNE     XDELAY
        RTS

*X points to 6 segment patterns, shown on the 6 digits
XSHOW6  STX     TMP
        JSR     XREDIS
        LDAB    #6
SH6A    LDX     TMP
        LDAA    0,X
        INX
        STX     TMP
        JSR     XOUTCH
        DECB
        BNE     SH6A
        RTS


* segment patterns for 0 1 2 3 4 5 6 7 8 9 A b C d E F
SEGTAB  FCB     $3F,$06,$5B,$4F,$66,$6D,$7D,$07
        FCB     $7F,$6F,$77,$7C,$39,$5E,$79,$71
* "HELLO "
HELLO   FCB     $76,$79,$38,$38,$3F,$00

        ORG     $FCBC
REDIS   JMP     XREDIS
        ORG     $FE3A
OUTCH   JMP     XOUTCH

        ORG     $FFF8
        FDB     IRQSVC          $FFF8 IRQ
        FDB     SWISVC          $FFFA SWI
        FDB     NMISVC          $FFFC NMI
        FDB     RESET           $FFFE RESET
        END
