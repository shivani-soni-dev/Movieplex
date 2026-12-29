import { Key } from 'lucide-react'
import React from 'react'

function Navbar2() {
  return (
    <div className='navbar2  bg-[#111A2D]  flex px-40 gap-15 pt-2 pb-2'>

        {['Movies','Cinemas','Coming Soon','Offers','Food','My Bookings'].map((item,index)=>(
           <h1 key={index}  className='text-[#C5D0DE]'>  {item}</h1>
        ))}
    </div>
  )
}

export default Navbar2
