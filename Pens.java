package me.junying.floatink;
final class Pens {
 static final int[] order={8,6,5,4,3,2,0,1,7};
 static final int defaults=(1<<8)|(1<<2)|(1<<1)|(1<<7);
 static boolean has(int mask,int k){return (mask&(1<<k))!=0;}
 static int toggle(int mask,int k){int next=mask^(1<<k);return next==0?mask:next;}
 static int first(int mask){for(int i=order.length-1;i>=0;i--)if(has(mask,order[i]))return order[i];return 7;}
}
