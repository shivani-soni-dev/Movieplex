import React from 'react'
import {Search,Menu} from 'lucide-react'

export default function Navbar1() {
  return (
    <div className='navbar border-b-2  border-[#151E2D] p-4 px-40 flex gap-6'>
        <div className='text-[2.8vh]'>🎬</div>
        <div className='logo text-2xl -ml-5 text-[#F1F5F9]'>
        Movieplex
        </div>

        <div className='searbar border-none bg-[#C5D0DE] cursor-text items-center flex rounded-2xl  gap-3 pl-3'>
            < Search color='#080F1E' size={20} />
            <input className='text-[#041225] pt-1   w-110 pb-1  outline-none rounded-2xl' type="text" placeholder='Search Movies' />
        </div>

        <div className='rightsection flex gap-5 cursor-pointer'>
             <div className='place pl-100 text-[2.5vh]'>
                place
            </div>

            <div className='signin bg-[#A78BFA]  w-20  rounded-[1.5vh] '>
                <button className='items-center justify-center ml-4.5 mt- pt-1 cursor-pointer'>signin</button>
            </div>

            <div className='menu text-amber-50 '>
                <Menu size={30}/>
            </div>

        </div>
      
    </div>
  )
}


